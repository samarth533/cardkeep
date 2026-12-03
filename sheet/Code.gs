/**
 * CardKeep: Google Sheet data endpoint.
 *
 * Paste this into the sheet via Extensions → Apps Script, set SECRET below,
 * then Deploy → New deployment → Web app:
 *   Execute as:      Me
 *   Who has access:  Anyone
 * The sheet itself stays private. The script only answers requests that carry SECRET.
 */

// Change this to a long random string (30+ characters) and enter the same value in the app.
const SECRET = 'CHANGE-ME';

// Tab to read. If there is no tab with this name, the first tab is used.
const TAB_NAME = 'Cards';

function doGet(e) {
  if (SECRET === 'CHANGE-ME' || SECRET.length < 16) {
    return json_({ error: 'Set a long SECRET in the Apps Script first, then redeploy.' });
  }
  const given = (e && e.parameter && e.parameter.token) || '';
  if (given !== SECRET) {
    Utilities.sleep(1000); // slow down guessing
    return json_({ error: 'Wrong secret key' });
  }
  const book = SpreadsheetApp.getActiveSpreadsheet();
  const sheet = book.getSheetByName(TAB_NAME) || book.getSheets()[0];
  // Display values = exactly what you see in the cells (keeps leading zeros in text-formatted cells).
  const rows = sheet.getDataRange().getDisplayValues();
  return json_({ rows: rows, updated: new Date().toISOString() });
}

function json_(obj) {
  return ContentService.createTextOutput(JSON.stringify(obj)).setMimeType(ContentService.MimeType.JSON);
}
