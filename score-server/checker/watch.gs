/**
 * The watcher of the score server, a script for Google Apps Script (../README.md, "The watcher"). Once a day
 * it reads lists/alive.json, which the checker stores after each start, and mails its owner if the file is
 * missing, older than 26 hours or does not say "good". It holds no secret: the address is public, and the
 * address of the owner is the script property MAIL_TO.
 */
var ALIVE = 'https://micropolis-scores.daniel-heid.de/lists/alive.json';
var OLDEST_HOURS = 26;
// the clocks of the two servers need not agree to the second
var AHEAD_HOURS = 1;

/** Whether this answer to the request for the file is a sign of life of today that says good. */
function isWell(status, body, now) {
  if (status !== 200) {
    return false;
  }
  try {
    var content = JSON.parse(JSON.parse(body).content);
    var hours = (now - Date.parse(content.updated)) / 3600000;
    // a time that cannot be read gives NaN, which is in no range
    return content.path === 'alive.json' && content.check === 'good' && hours <= OLDEST_HOURS && hours >= -AHEAD_HOURS;
  } catch (notJson) {
    return false;
  }
}

/** The function of the daily trigger. */
function watch() {
  var status = 0;
  var body = '';
  try {
    var response = UrlFetchApp.fetch(ALIVE, {muteHttpExceptions: true, followRedirects: false});
    status = response.getResponseCode();
    body = response.getContentText();
  } catch (unreachable) {
    // the status stays 0
  }
  if (!isWell(status, body, Date.now())) {
    MailApp.sendEmail(
      PropertiesService.getScriptProperties().getProperty('MAIL_TO'),
      'Score server: something is wrong',
      'Something is wrong with the score server. Look at the log of its checker.');
  }
}
