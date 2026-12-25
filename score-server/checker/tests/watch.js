// The watcher (../watch.gs) with fakes for what Apps Script gives it. One line per check.
'use strict';
const fs = require('fs');
const vm = require('vm');

const source = fs.readFileSync(process.argv[2], 'utf8');
const hour = 60 * 60 * 1000;
let failures = 0;

function check(name, expected, actual) {
  if (expected === actual) {
    console.log('ok    ' + name);
  } else {
    console.log('FAIL  ' + name + ': expected ' + expected + ', got ' + actual);
    failures++;
  }
}

// lists/alive.json as the courier stores it
function alive(hoursAgo, word, path = 'alive.json') {
  const updated = new Date(Date.now() - hoursAgo * hour).toISOString().replace(/\.\d+Z$/, 'Z');
  return JSON.stringify({content: JSON.stringify({path, updated, check: word}), signature: 'x'});
}

// runs the watcher once against one answer of the server and returns what it did
function watch(status, body) {
  const done = {addresses: [], mails: []};
  const context = vm.createContext({
    UrlFetchApp: {
      fetch(address) {
        done.addresses.push(address);
        if (status === 0) {
          throw new Error('unreachable');
        }
        return {getResponseCode: () => status, getContentText: () => body};
      },
    },
    PropertiesService: {getScriptProperties: () => ({getProperty: (name) => (name === 'MAIL_TO' ? 'owner' : null)})},
    MailApp: {sendEmail: (to, subject, text) => done.mails.push({to, subject, text})},
  });
  vm.runInContext(source, context);
  context.watch();
  return done;
}

const good = watch(200, alive(1, 'good'));
check('a good file of this morning sends nothing', 0, good.mails.length);
check('and only the one public file is read',
  'https://micropolis-scores.daniel-heid.de/lists/alive.json', good.addresses.join(' '));
check('25 hours are not yet old', 0, watch(200, alive(25, 'good')).mails.length);

const wrong = {
  'a missing file': [404, 'Not Found'],
  'a server that does not answer': [0, ''],
  'an old file': [200, alive(27, 'good')],
  'a file from the future': [200, alive(-2, 'good')],
  'a bad result': [200, alive(1, 'bad')],
  'another word': [200, alive(1, 'fine')],
  'another file of the server': [200, alive(1, 'good', 'status/a.json')],
  'no JSON': [200, '<html>'],
  'JSON without content': [200, 'null'],
  'a time that is none': [200, JSON.stringify({content: '{"path":"alive.json","updated":"soon","check":"good"}'})],
};
const texts = new Set();
for (const [name, [status, body]] of Object.entries(wrong)) {
  const {mails} = watch(status, body);
  check(name + ' is written to the owner', 'owner', mails.map((mail) => mail.to).join(' '));
  mails.forEach((mail) => texts.add(mail.subject + '\n' + mail.text));
}
check('every mail says the same, only that something is wrong', 1, texts.size);

process.exit(failures === 0 ? 0 : 1);
