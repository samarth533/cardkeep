package com.samarth.cardkeep

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class UiState(
    val loaded: Boolean = false,
    val cards: List<Card> = emptyList(),
    val syncedAt: Long? = null,
    val syncing: Boolean = false,
    val error: String? = null,
    val config: Config? = null,
    val source: Source = Source.LOCAL,
    /** Cards last synced from the sheet (kept so they can be copied into the app). */
    val sheetCards: List<Card> = emptyList(),
)

class VaultViewModel(app: Application) : AndroidViewModel(app) {
    private val store = Store(app)

    var state by mutableStateOf(UiState())
        private set

    /** Called once after the first unlock: show the saved copy instantly, then refresh from the sheet. */
    fun start() {
        if (state.loaded) return
        viewModelScope.launch {
            val (cache, config) = withContext(Dispatchers.IO) { store.loadCache() to store.loadConfig() }
            val source = withContext(Dispatchers.IO) { store.source() }
            var local = withContext(Dispatchers.IO) { store.loadLocal() }
            // Demo build only: fill the app with fake sample cards for screenshots.
            if (BuildConfig.DEMO && local.isEmpty() && source == Source.LOCAL) {
                local = demoCards()
                withContext(Dispatchers.IO) { store.saveLocal(local) }
            }
            state = state.copy(
                loaded = true,
                source = source,
                cards = if (source == Source.LOCAL) local else cache?.cards ?: emptyList(),
                sheetCards = cache?.cards ?: emptyList(),
                syncedAt = cache?.syncedAt,
                config = config,
            )
            // Sheet mode: sync at most once a day automatically; pull down to refresh any time.
            if (source == Source.SHEET && config != null && !syncedToday(cache?.syncedAt)) sync()
        }
    }

    /** Coming back to the app on a new day also triggers the daily sync. */
    fun syncIfStale() {
        if (state.loaded && state.source == Source.SHEET && state.config != null && !syncedToday(state.syncedAt)) sync()
    }

    private fun syncedToday(at: Long?): Boolean {
        if (at == null) return false
        val day = java.time.Instant.ofEpochMilli(at).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        return day == java.time.LocalDate.now()
    }

    fun sync() {
        val cfg = state.config ?: return
        if (state.syncing || state.source != Source.SHEET) return
        state = state.copy(syncing = true, error = null)
        viewModelScope.launch {
            try {
                val cards = fetchCards(cfg)
                val now = System.currentTimeMillis()
                withContext(Dispatchers.IO) { store.saveCache(Cache(cards, now)) }
                state = state.copy(
                    cards = if (state.source == Source.SHEET) cards else state.cards,
                    sheetCards = cards, syncedAt = now, syncing = false,
                )
            } catch (e: Exception) {
                val msg = when (e) {
                    is java.net.UnknownHostException, is java.net.ConnectException,
                    is java.net.SocketTimeoutException -> "Offline: showing your saved copy"
                    else -> e.message ?: e.javaClass.simpleName
                }
                state = state.copy(syncing = false, error = msg)
            }
        }
    }

    fun saveConfig(url: String, token: String) {
        val cfg = Config(url.trim(), token.trim())
        viewModelScope.launch {
            withContext(Dispatchers.IO) { store.saveConfig(cfg); store.setSource(Source.SHEET) }
            state = state.copy(config = cfg, source = Source.SHEET, cards = state.sheetCards)
            sync()
        }
    }

    // ------------------------------------------------ in-app cards

    fun setSource(src: Source) {
        if (src == state.source) return
        viewModelScope.launch {
            val local = withContext(Dispatchers.IO) { store.setSource(src); store.loadLocal() }
            state = state.copy(source = src, error = null, cards = if (src == Source.LOCAL) local else state.sheetCards)
            if (src == Source.SHEET && state.config != null && !syncedToday(state.syncedAt)) sync()
        }
    }

    private fun persistLocal(cards: List<Card>) {
        state = state.copy(cards = cards)
        viewModelScope.launch(Dispatchers.IO) { store.saveLocal(cards) }
    }

    /** [index] null = add a new card at the end. */
    fun saveCard(index: Int?, card: Card) {
        if (state.source != Source.LOCAL) return
        val list = state.cards.toMutableList()
        if (index == null || index !in list.indices) list += card else list[index] = card
        persistLocal(list)
    }

    fun deleteCard(index: Int) {
        if (state.source != Source.LOCAL || index !in state.cards.indices) return
        persistLocal(state.cards.toMutableList().also { it.removeAt(index) })
    }

    /** Copy the last-synced sheet cards into the app and switch to in-app cards. */
    fun importSheetCards() {
        val cards = state.sheetCards
        viewModelScope.launch {
            withContext(Dispatchers.IO) { store.saveLocal(cards); store.setSource(Source.LOCAL) }
            state = state.copy(source = Source.LOCAL, cards = cards, error = null)
        }
    }

    suspend fun backupBytes(password: CharArray): ByteArray = withContext(Dispatchers.Default) {
        Backup.encrypt(if (state.source == Source.LOCAL) state.cards else store.loadLocal(), password)
    }

    /** Replaces the in-app cards with the backup's and switches to in-app cards. Returns the count. */
    suspend fun restore(file: ByteArray, password: CharArray): Int {
        val cards = withContext(Dispatchers.Default) { Backup.decrypt(file, password) }
        withContext(Dispatchers.IO) { store.saveLocal(cards); store.setSource(Source.LOCAL) }
        state = state.copy(source = Source.LOCAL, cards = cards, error = null)
        return cards.size
    }

    fun clearAll() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { store.clearAll() }
            state = UiState(loaded = true)
        }
    }
}

/** Fake cards for the demo build (standard test numbers; dates placed around today). */
private fun demoCards(): List<Card> {
    val today = java.time.LocalDate.now().dayOfMonth
    fun d(offset: Int) = (((today - 1 + offset) % 28 + 28) % 28 + 1).toString()
    return listOf(
        Card("Travel Rewards", "4111111111111111", "ALEX MORGAN", "08/29", "123", "4821", d(18), d(3), "Signature", "#0B1F5C"),
        Card("Everyday Cashback", "5555555555554444", "ALEX MORGAN", "11/28", "456", "1907", d(4), d(22), "World", "#2E7D5B"),
        Card("Platinum Edge", "378282246310005", "ALEX MORGAN", "03/30", "7890", "0051", d(12), d(6), "Platinum", "#1A1A1A"),
        Card("Fuel Saver", "6521000000001234", "ALEX MORGAN", "05/27", "321", "7744", d(25), d(14), "Select", "#6A1B9A"),
    )
}
