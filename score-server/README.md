# Score server

Takes the runs that players publish to the online highscores, and their requests to remove them, and keeps them until the
checker fetches them ([#1593](https://github.com/dheid/micropolis/issues/1593)). What the data is for, who sees it and
what protects it is in [docs/HIGHSCORES.md](../docs/HIGHSCORES.md). It is PHP without libraries for ordinary web space
and shares no file with the [report server](../report-server/README.md), so that a change of one cannot open the other.

**It is installed since 2026-12-25 and open since the release of 3.12.0**, after the security review
([#1605](https://github.com/dheid/micropolis/issues/1605)); [the switch](#the-switch) closes it. [Install
it](#install-it) says how it was set up, and a script [checks it from outside](#check-it-from-outside).

## What it needs

PHP 8.2 or newer with OpenSSL. Only the folder `public/` may be reachable from the web, over HTTPS; `src/`, `state/` and
the [public keys](#keys) lie beside it. `post_max_size` must be at least `6M`, and PHP's `open_basedir`, if set, must
include this folder, to which each script narrows it first. PHP writes `state/` and `public/lists/`. It needs no
configuration; `config.php` beside `public/` may change the [limits](#limits). Apache reads `public/.htaccess`, which
needs `mod_rewrite`, `mod_headers` and `AllowOverride All`, and PHP as CGI or FastCGI reads `public/.user.ini`.

## Install it

Once, by hand, in the panel of the web space; the names there can differ a little. Later changes are [uploaded by hand
too](#update-to-a-new-version). **Touch no DNS entry, no mailbox and no other site**: the
name of the server already leads to the web space, and its e-mail and other sites depend on the rest.

1. Make the [keys](#keys) and commit the two public ones.
2. Build the file to upload from the committed files, and keep the SHA-256 that it prints:

   ```bash
   score-server/package.sh ~/score-server.zip
   ```

   It holds `public/`, `src/`, `config.example.php` and the public keys, and no test, state or configuration. Without a
   committed key it stops; `--without-key` before the file name makes it all the same, but such a server refuses the
   checker.

3. Create the subdomain `micropolis-scores` with the folder **`micropolis-scores/public`** as its document root, so that
   the folders beside `public/` cannot be reached.

4. Get a certificate for **this one name**: no wildcard (that needs DNS entries), no `www`, nothing for mail, and let it
   renew by itself.

5. In the hosting settings of the subdomain:

   - permanent redirect from HTTP to HTTPS **on**;
   - **PHP 8.5** as a FastCGI application **served by Apache**, so that `.htaccess` and `.user.ini` count;
   - the support for CGI, FastCGI and SSI scripts of your own **off**;
   - HSTS of the panel **off**: `.htaccess` sends it for this name alone, for one day, so that a mistake such as a wrong
     certificate is forgotten by the next.
6. In the PHP settings of the subdomain: `display_errors` **off**, `post_max_size` at least `8M`, and `open_basedir`
   exactly the folder of the server and the temporary one: `{WEBSPACEROOT}/micropolis-scores{/}{:}{TMP}{/}`. With the
   document root alone the scripts cannot reach `src/`; with the whole web space, code put here could read the other
   sites. For the same reason, if the panel has the field `disable_functions`:
   `exec,passthru,shell_exec,system,proc_open,popen,pcntl_exec,mail`.

   A panel may offer only fixed values. Then take the one with the whole web space, because each script narrows it to its
   folder first.

7. Web statistics **off**.

8. In the file manager, upload the ZIP into `micropolis-scores/`, the folder above `public/`, and extract it there. See
   that `public/.htaccess` and `public/.user.ini` are there (they may be hidden), then delete the ZIP.

9. Run the [check](#check-it-from-outside) from your own computer, and repeat until it is green. PHP may need five minutes
   to read a new `.user.ini`, and a new certificate some minutes to be given out.

10. Do the [checks by hand](#by-hand), and decide about [nginx](#nginx-and-the-lists).

## Check it from outside

```bash
score-server/check-installation.sh https://micropolis-scores.daniel-heid.de
```

It needs bash, curl, openssl and coreutils, and only reads: `GET` requests and requests that the server must refuse.
Of the [limits](#limits) of your address it uses **2 of the 60** other requests an hour (`work.php` and `run.php` without
a signature) and none of the 20 submissions, so it can run every day and by hand too. It looks at:

- the redirect to HTTPS, the certificate (for this name, at least 14 more days) and that TLS 1.0 and 1.1 are refused;
- that nothing beside `public/` and nothing but the scripts and lists is given out, in several spellings, and no list of
  files;
- the refusals of each script: method, header, signature and size;
- that no answer names the version of PHP, sets a cookie or shows the text of an error;
- the headers `X-Content-Type-Options`, `Strict-Transport-Security` and, of a list, `Cache-Control`;
- the clock of the server.

Each finding is a line `FINDING` that says what is open and what to do. A line `skipped` says what could not be seen: a
list that does not exist yet (name another one with `--list status/<id>.json`, a path below `lists/`), the size limits
and the answer to a `GET` of a [closed](#the-switch) server, or an openssl that cannot offer old TLS. The exit status is
`0` if all is right, `1` with findings and `2` if the server cannot be reached or the call is wrong. `--ca-file`,
`--http-at` and `--https-at` are for the tests.

### By hand

These need a change of the server or a second connection:

- **The address**: this sends 21 requests that keep nothing. 20 answer `400` and the last one `429`:

  ```bash
  for i in $(seq 21); do curl -s -o /dev/null -w '%{http_code}\n' -H 'X-Micropolis-Score: 1' -d junk=1 \
    https://micropolis-scores.daniel-heid.de/submit.php; done
  ```

  Then send one from another connection (the computer on the network of a phone, or a job in the cloud that runs once
  and is deleted afterwards): it must answer `400`. If it answers
  `429` too, a proxy in front hides the addresses, all players share one limit, and the server must not be opened like
  this. From the first connection, `-H 'X-Forwarded-For: 203.0.113.7'` must not lift the limit. It ends after an hour.

- **Nothing in `lists/` runs**: put a file `x.php` with `<?php echo 'run';` and a copy of it named `x.php.json` into
  `public/lists/`, run the check, which must stay green, and remove both.

- **The switch**: create `state/closed`; a request as above now answers `503`. Delete the file again.

`enable_post_data_reading` is off by `.user.ini`, which cannot be seen from outside; it holds with PHP as FastCGI.

### nginx and the lists

Many web spaces have nginx in front of Apache, which can give out files itself, past `.htaccess`. To try it: put a file
`public/lists/try/summary.json` with `{}` there, switch on in the panel that nginx gives out `json` files itself, and run
the check with `--list try/summary.json`, with the two `x.php` files above in place. If it stays green, the setting may
stay; if it names a missing header or a file that is given out, switch it off. Remove the files you made.

## Update to a new version

By hand (maintainer decision of 2026-12-25), because PHP cannot be kept away from the other sites of the web space there: a
login for uploads in GitHub would open all of them. A web space of its own would change that.

1. Build the ZIP of the new commit with `package.sh`.
2. In `micropolis-scores/`, delete `src/` and the `.php` files of `public/`, then upload and extract the ZIP. **`state/`,
   `config.php` and `public/lists/` must stay**: the ZIP holds none of them.
3. Run the [check](#check-it-from-outside).

## In an emergency

1. **Close** publishing and removing: create `state/closed` ([the switch](#the-switch)). The lists stay readable, and the
   checker keeps working.
2. **Switch the subdomain off** in the panel if the server itself may be broken into. The game shows the lists it read
   last, then its local list; runs that waited stay in `state/`.
3. **Replace the key** if the checker's key may have been seen ([Keys](#keys), [in the cloud](#a-new-key)).
4. **Read the logs** in the panel: the access log of the web server (it holds addresses) and the error log of PHP, where
   the scripts name only the kind of a failure and its place. Those of the checker are [in the
   cloud](#the-checker-in-the-cloud).
5. **[Store all lists again](#store-all-lists-again)** after deleted or changed files, and
   [bring back an old version](#bring-back-an-old-version) if the entries themselves are wrong.

## The requests of the game

Both are a `POST` of an ordinary form (`application/x-www-form-urlencoded`) with the header `X-Micropolis-Score: 1`, so
that no web page can send one through the browser of a visitor. Every value must match as a whole; a missing, unknown or
doubled field refuses the request, and nothing of it is kept.

### `submit.php`: publish a run

|   Field    |                                                Content                                                 |
|------------|--------------------------------------------------------------------------------------------------------|
| `protocol` | `1`                                                                                                    |
| `id`       | A random UUID in small letters, made by the game                                                       |
| `key`      | SHA-256 of the text of the deletion key, 64 hex digits in small letters                                |
| `game`     | Version of the game, `x.y.z`                                                                           |
| `board`    | The [path of the board](../docs/HIGHSCORES.md#data), for example `after-10-years/none/modern/medium`   |
| `value`    | Points or weeks: 0 to 2147483647, without sign or leading zeros                                        |
| `name`     | The public name as `<first word>-<second word>-<number>`: two indexes from 0 to 999 and 1000 to 9999   |
| `platform` | `desktop` or `android`                                                                                 |
| `country`  | Two capital letters; may be left out                                                                   |
| `group`    | SHA-256 of the code of a group, 64 hex digits in small letters; may be left out                        |
| `moves`    | The record of the run as Base64 with the URL alphabet and without padding, at most 1 MiB before coding |

The same id again changes nothing while the run waits, so the game may send it again.

### `delete.php`: remove a run

|  Field   |                     Content                      |
|----------|--------------------------------------------------|
| `id`     | The id of the run                                |
| `secret` | The deletion key: 64 hex digits in small letters |

A run that still waits is deleted at once if the key fits. The request is kept for the checker in every case, because it
may have fetched the run before; it checks the key against the published run.

### Answers to the game

An answer has no content. `204` means taken, and `delete.php` answers it whether the id exists and the key fits or not,
so nobody learns which ids there are. `400` is a wrong field or form, `403` a missing header, `405` another method than
`POST`, `413` too large, `429` too many requests of this sender and `503` that the server is closed or cannot keep it now
(the place in the code is in the error log of PHP, never anything of the request). The scripts log no address of a
sender and store it only as a [keyed hash](#limits); the web server itself may log requests, as for every web page.

## The requests of the checker

|                           Request                            |                  What it does                   |     Answer      |
|--------------------------------------------------------------|-------------------------------------------------|-----------------|
| `GET work.php`                                               | Tells what waits                                | `200` with JSON |
| `GET run.php?id=<id>`                                        | Gives one waiting run                           | `200` with JSON |
| `POST store.php` (`Content-Type: application/json`)          | Stores and removes lists, finishes what is done | `204`           |
| `POST backup.php` (`Content-Type: application/octet-stream`) | Keeps the backup of the entries                 | `204`           |

### Signature

The server holds no secret. Each request has two headers:

|        Header        |                                               Content                                               |
|----------------------|-----------------------------------------------------------------------------------------------------|
| `X-Scores-Time`      | Milliseconds since 1970 in UTC, 13 digits                                                           |
| `X-Scores-Signature` | Base64 (standard alphabet, one line) of the ECDSA P-256 signature with SHA-256, DER as OpenSSL does |

Signed are these five lines, **each with a line break (`\n`) at its end, the last one too**:

```text
micropolis-scores-request
<method: GET or POST>
<script with its query, as sent: work.php, run.php?id=<id> or store.php>
<the value of X-Scores-Time>
<SHA-256 of the body as 64 hex digits in small letters; of nothing for a GET>
```

The time may differ from the clock of the server by at most 300 seconds, and it must be **later than that of the last
accepted request**, so a request that somebody listened to cannot be sent again. The server keeps that time in
`state/last-request` before the request does anything. Milliseconds let requests follow each other without waiting; send
them one after the other, not in parallel. Take them as below, not with `date +%s%3N`: some versions of `date` (uutils on
Ubuntu) print that without its leading zeros.

```bash
server=http://127.0.0.1:8000               # for a try: php -S 127.0.0.1:8000 -t public
key=$HOME/keys/scores-private.pem          # never in the repository

request() { # <method> <script with query> [<file with the body>]
  local time signature body=${3:-/dev/null} data=()
  [ -z "${3:-}" ] || data=(-H 'Content-Type: application/json' --data-binary "@$3")
  time=$(date +%s%N | cut -c 1-13)
  signature=$(printf 'micropolis-scores-request\n%s\n%s\n%s\n%s\n' "$1" "$2" "$time" \
    "$(sha256sum "$body" | cut -d ' ' -f 1)" | openssl dgst -sha256 -sign "$key" | openssl base64 -A)
  curl --fail -sS -X "$1" -H "X-Scores-Time: $time" -H "X-Scores-Signature: $signature" "${data[@]}" "$server/$2"
}

request GET work.php >work.json
id=$(jq -r '.runs[0]' work.json)
request GET "run.php?id=$id" >"$id.run.json"
request POST store.php change.json
```

**The clock**: if the clocks of server and checker differ by more than 300 seconds, every request is refused until they
agree again. If both were ahead together for a while, `state/last-request` lies in the future and refuses everything until
that time has come; delete the file then (in the file manager of the web space). The same repairs a damaged file, which
is answered with `503`. Deleting it lets at most the requests of the last 300 seconds be sent once more.

### `work.php`

```json
{"runs":["8f14e45f-ceea-467f-a0e6-1b2c3d4e5f60"],"removals":[{"id":"8f14e45f-ceea-467f-a0e6-1b2c3d4e5f60","secret":"<64 hex digits>"}]}
```

`runs` holds the ids of at most 100 waiting runs and `removals` at most 1000 requests for removal, both the oldest first;
the rest follows when these are finished. One id can have several requests, one for each secret. The server cannot tell
whether a secret is right: the checker compares its SHA-256 with the `key` of the entry, and finishes every request it has
dealt with, a wrong one too, or wrong ones would fill the answer.

### `run.php`

The run as it is kept, byte by byte (see [below](#what-it-keeps)). `404` if none waits under the id, for example because
its player removed it.

```json
{"id":"…","key":"…","game":"3.11.0","board":"after-10-years/none/modern/medium","value":1554,"name":"12-63-4821","platform":"desktop","country":"DE","day":"2026-12-25","moves":"AAECAwQ"}
```

### `store.php`

At most 6,000,000 bytes, with exactly these members; each may be empty:

```json
{
  "files": [{"path": "after-10-years/none/modern/medium/all/everyone/summary.json", "text": "{\"content\":\"…\"}"}],
  "remove": ["status/8f14e45f-ceea-467f-a0e6-1b2c3d4e5f60.json"],
  "done": {
    "runs": [{"id": "8f14e45f-ceea-467f-a0e6-1b2c3d4e5f60", "hash": "<SHA-256 of the answer of run.php>"}],
    "removals": [{"id": "8f14e45f-ceea-467f-a0e6-1b2c3d4e5f60", "hash": "<SHA-256 of the secret>"}]
  }
}
```

- A `path` must match `([a-z0-9-]{1,48}/){1,7}[a-z0-9-]{1,48}\.json` as a whole, or be `alive.json`
  ([the sign of life](#the-daily-check-and-the-sign-of-life)), and lands below `public/lists/`. No path may occur twice,
  neither in one of `files` and `remove` nor in both.
- A `text` is a string that is itself valid JSON, at most 1,000,000 bytes. It is stored as it is.
- The whole request is checked before the first file is written; one wrong part refuses all of it with `400`. A symbolic
  link on the way to a path refuses it with `503`.
- Then the files are stored, each as a whole, then the paths of `remove` are removed (one that is not there is fine, and
  folders left empty go too), then what `done` names is deleted. A request that ends halfway leaves every list readable
  and has finished nothing unless all lists are done: send it again.
- Larger changes come in several requests, with `done` filled only in the last one.
- `done.runs` deletes a waiting run only if it still has that `hash` (`sha256sum` of the file that `run.php` gave). A
  player may have removed it and sent it again meanwhile; that one stays and is listed again.
- `done.removals` deletes just the request with this id and secret (`printf %s "$secret" | sha256sum`). A request with
  another secret, or one that came after `work.php`, stays.

### `backup.php`

The body is the encrypted [backup of the entries](#the-backup-of-the-entries), 1 to 6,000,000 bytes. It replaces the
one before as a whole. No script gives it out.

### With the programs of the lists

`SplitRuns`, `VerifyRuns` and `BuildLists` work on files ([docs/HIGHSCORES.md](../docs/HIGHSCORES.md#the-lists)). Save
the answer of `run.php` unchanged as `<id>.submission.json`, and each entry of `removals` (its `id` and `secret`) as
`<id>.<SHA-256 of the secret>.removal.json`. The files of `lists/` and the paths of `remove.json` become `files` and
`remove`. `done.json` holds only ids: for each of them, name in `done.runs` the SHA-256 of its submission file, if there
is one, and in `done.removals` every request file of the id, whose name already holds the hash. What arrived after the
fetch has no file and so stays. Take these hashes before the files are deleted, which happens before `done` is sent.

### Answers to the checker

`400` for a wrong query or change or an empty backup, `403` for a missing or wrong signature, time or repetition, and
while there is no public key, `404` for no such run, `405` for the wrong method, `413` for a body that is too large (a `GET` has none),
`429` instead of `403` for a sender that [failed too often](#limits) and `503` as above. Refusals have no content.

## Limits

A flood gets quick refusals and fills no disk. `config.php`, copied from
[config.example.php](config.example.php), may change each of these values; a wrong name or value refuses every request
with `503`.

|         Name         |     Default |                       Limit                       |     Beyond it      |
|----------------------|------------:|---------------------------------------------------|--------------------|
| `submissionsPerHour` |          20 | Submissions of one sender within an hour          | `429`              |
| `requestsPerHour`    |          60 | Any other requests of one sender within an hour   | `429`              |
| `submissionsPerDay`  |       1,000 | Runs kept within 24 hours                         | `503`              |
| `waitingRuns`        |         500 | Runs that wait                                    | `503`              |
| `stateBytes`         | 200,000,000 | Waiting runs and requests for removal in `state/` | `503` for runs     |
| `removalRequests`    |       2,000 | Requests for removal that wait                    | `503`              |
| `senders`            |      10,000 | Senders remembered within an hour                 | `503` for new ones |

- A request is refused by the first reason of these: the switch, method, header, size, the limit of the day or the sender,
  its fields, the room on the disk. The first five read nothing of the body. A request that only the limits refuse writes
  nothing and waits for no lock.
- A **sender** is the address of the connection, never one that a header names; with IPv6 the first 64 bits, and an IPv4
  address that arrives as IPv6 counts as itself. `state/limits.json` holds only a hash with a random key; the next write
  an hour later drops it, and a new key is made once nobody is remembered.
- **The checker is never refused for what others do.** A request with a right signature passes whatever was counted. Only
  requests without one count, for their sender. So that a stranger with a right time and a wrong signature cannot make
  `store.php` or `backup.php` read and hash 6 MB again and again, the body is not read for a sender that failed
  `requestsPerHour` times, except for an address from which a signed request was accepted within the hour. The checker asks `work.php`, which
  has no body, before it stores, so its address is such a one.
- **Requests for removal**: the last quarter of `removalRequests` takes only the first three requests that a sender
  makes within an hour, so that a few addresses cannot fill all of them. A request with the right key of a run that still
  waits is always kept, and a repeated request is taken. Many addresses together can still fill the
  room for a while; a refused player sends the request again later, and nothing already published changes.
- A lock that is not free after two seconds gives `503`, so that requests cannot pile up. Each script may compute for 10
  seconds; waiting does not count on Linux.
- A disk that takes nothing gives `503` and never leaves a half file.
- There is no scheduled task: each `work.php` removes runs that have waited 30 days and temporary files older than an
  hour, which requests that were killed leave behind.

### The switch

Create the file `state/closed` (in the file manager of the web space) to close `submit.php` and `delete.php` at once
with `503`; delete it to open them. The lists stay readable, and the checker keeps working.

## Keys

The checker signs its requests with its private key; the server knows the public one as `scores-public.pem` and a spare
one as `scores-public-spare.pem`, both in this folder. The game checks the lists with the same two keys
([docs/HIGHSCORES.md](../docs/HIGHSCORES.md#keys)). Without them the server refuses every
request of a checker. Each pair is made once, outside the repository:

```bash
openssl genpkey -algorithm EC -pkeyopt ec_paramgen_curve:P-256 -out scores-private.pem
openssl pkey -in scores-private.pem -pubout -out scores-public.pem
```

Only the public files are committed and uploaded. The private key of the checker goes where the checker reads it and
nowhere else, the private spare key is kept offline.

**Replacing a key** that was lost or may have been seen: let the checker sign with the spare key, which the server and the
game already accept, so nothing else changes at once. Then make a new pair, replace the public file of the old key with
the new public one in the repository and on the web space, and keep the new private key offline as the next spare. Games
released before still know the old key until they are updated.

## What it keeps

Below `state/`, which only the account of PHP may read (folders `0700`, files `0600`). Each file is written under a
temporary name and renamed, so that it is there as a whole or not at all.

|             File             |                                                             Content                                                             |
|------------------------------|---------------------------------------------------------------------------------------------------------------------------------|
| `pending/<id>.json`          | A run that waits: the fields without `protocol`, `value` as a number, `moves` as sent and `day`, the date of its arrival in UTC |
| `deletions/<id>.<hash>.json` | A request for removal: `id` and `secret`; `<hash>` is the SHA-256 of the secret                                                 |
| `last-request`               | The time of the last accepted request of the checker; `request.lock` guards it                                                  |
| `limits.json`                | The [count](#limits) of the requests; `limits.lock` guards it, `state.lock` the runs and requests                               |
| `entries.gpg`                | The encrypted [backup of the entries](#the-backup-of-the-entries); `stateBytes` does not count it                               |
| `closed`                     | Not made by the server: the [switch](#the-switch)                                                                               |

A request has a file for each secret, so that somebody who only knows the id, which is public, cannot replace the request
of the owner by one with a wrong key. A repeated request keeps the file it has.

The lists lie in `public/lists/`, which the web server reads (folders `0755`, files `0644`).

## The checker

`checker/` plays the waiting runs again with the released game, builds and signs the lists and stores them on the server
([#190](https://github.com/dheid/micropolis/issues/190)). What it proves and why it is split in two is in
[docs/HIGHSCORES.md](../docs/HIGHSCORES.md#the-checker-two-jobs-in-the-cloud-without-an-address). It runs
[in the cloud](#the-checker-in-the-cloud) as two jobs of Google Cloud Run, or with the same image
[on a computer](#set-it-up-on-a-computer) with Docker. **It is set up in the cloud since 2026-12-25** and starts
every six hours; the [very first publish](#set-it-up) and the check of the speed were made that day.

|        Script        |                                                             What it does                                                             |
|----------------------|--------------------------------------------------------------------------------------------------------------------------------------|
| `check-scores.sh`    | One check: fetch, replay, publish, each in a container of the same image                                                             |
| `courier.sh fetch`   | Fetches runs and requests for removal, and the releases that the runs need                                                           |
| `replay.sh`          | Replays each run in its own JVM and writes its verdict; no network, no key                                                           |
| `courier.sh publish` | Builds the lists, saves the entries, stores the lists and finishes what is done on the server                                        |
| `courier.sh alive`   | Makes the [daily check](#the-daily-check-and-the-sign-of-life) and the [backup](#the-backup-of-the-entries), stores the sign of life |
| `cloud.sh`           | The courier in the cloud: fetch, start the replay job, wait for it, publish, alive                                                   |
| `setup-cloud.sh`     | Creates everything in a Google Cloud project                                                                                         |
| `watch.gs`           | [The watcher](#the-watcher), which runs in Google Apps Script                                                                        |

### Set it up on a computer

It needs bash, Docker, `flock`, `realpath`, tar and unzip, and a player JAR built from your checkout (`./gradlew
shadowJar` in the root of the repository). Everything else is in the image, which `check-scores.sh` builds from
`checker/Dockerfile` with the newest JAR of `build/libs`. Make three empty folders that stay, outside the repository,
and a [key](#keys):

```bash
mkdir -p ~/scores/runs ~/scores/verdicts ~/scores/entries
export MICROPOLIS_SCORE_SERVER=https://micropolis-scores.daniel-heid.de
export MICROPOLIS_SCORE_KEY=~/scores/scores-private.pem
MICROPOLIS_SCORE_FIRST_START=1 checker/check-scores.sh ~/scores/runs ~/scores/verdicts ~/scores/entries
```

`MICROPOLIS_SCORE_FIRST_START=1` allows to start without any entries. Set it only until the first check that had
something to publish has written `entries/state-1.json`, never later: everywhere else missing entries end the courier,
because publishing from nothing would empty all lists.

|   Folder   |                                              Content                                              |                                 If it is lost                                  |
|------------|---------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------|
| `runs`     | Waiting submissions and requests for removal as fetched; `games/` with the releases without media | Everything is fetched again                                                    |
| `verdicts` | `<id>.verdict.json`, and `<id>.started` with the number of tries of a run without verdict         | The runs are replayed again                                                    |
| `entries`  | `state-<n>.json`, all entries, and `state-<n>.sha256`, written after it; the newest ten are kept  | **All entries are lost** but those of the [backup](#the-backup-of-the-entries) |

Beside the states, `entries` holds `daily-check`, the day and result of the last check of the server, and a file
`removed-<day>-<id>` for each [removed entry](#removed-entries-stay-removed). `backup-key.asc` is yours to put there: the
public key of the [backup](#the-backup-of-the-entries).

The user that runs `check-scores.sh` owns the folders, and the containers use its user id (as root, 10001, which then
needs to write them). The key file is mounted into the courier only.

|             Variable              |                Default                |                               Meaning                               |
|-----------------------------------|---------------------------------------|---------------------------------------------------------------------|
| `MICROPOLIS_SCORE_SERVER`         | none                                  | The score server; `http` only for this computer                     |
| `MICROPOLIS_SCORE_KEY`            | none                                  | File of the private key, PEM with `BEGIN PRIVATE KEY`               |
| `MICROPOLIS_RELEASES`             | `https://github.com/dheid/micropolis` | The repository whose releases replay the runs                       |
| `MICROPOLIS_SCORE_FIRST_START`    | unset                                 | `1` for the very first publish                                      |
| `MICROPOLIS_SCORE_PUBLISH_ALL`    | unset                                 | `1` to [store all lists again](#store-all-lists-again)              |
| `MICROPOLIS_REPLAY_SECONDS`       | `540`                                 | Time of one replay; what is left waits (`replay.sh` without Docker) |
| `MICROPOLIS_RUN_SECONDS`          | `75`                                  | Time of one run (`replay.sh` without Docker)                        |
| `MICROPOLIS_CHECKER_JAR`          | newest JAR of `build/libs`            | The game for the image, which builds the lists                      |
| `MICROPOLIS_CHECKER_GAME`         | `micropolis.jar` beside `courier.sh`  | The same for `courier.sh` outside the image                         |
| `MICROPOLIS_CHECKER_IMAGE`        | built from `checker/`                 | Another image                                                       |
| `MICROPOLIS_SCORE_DOCKER_NETWORK` | `bridge`                              | Network of the courier; `host` for a server on this computer        |
| `MICROPOLIS_SCORE_WITHOUT_NNP`    | unset                                 | `1` leaves out `no-new-privileges`, see below                       |

Docker installed as a snap starts no container with `no-new-privileges` ("operation not permitted"). Install Docker as
a package if possible; else set `MICROPOLIS_SCORE_WITHOUT_NNP=1`. The image holds no program with a setuid bit, and the
containers have no capabilities, so the replay stays confined. A snap also sees only folders below the home directory.

The replay has a container with no network, a read-only file system, limits of memory and processes and no key; it reads
`runs` and writes `verdicts`. The oldest version of the game that is accepted is `OLDEST_GAME` in `courier.sh`. A run of
an older version or of one that is no release is refused as `OTHER_VERSION`; while a release cannot be downloaded, its
runs wait. One check downloads at most three releases.

### After a failure

Run the same command again. Every step can be repeated, wherever the check was cut off, and only one check runs at a
time. What the message says:

|                             Message                             |                                                                                                                                             |
|-----------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------|
| `work.php answered 403`                                         | The server does not know the key, or a clock is wrong ([the clock](#signature))                                                             |
| `store.php answered ...`                                        | The server refused or could not keep a list; its error log names the place. The entries are saved, and the next check sends the files again |
| `the list of the releases cannot be had`                        | Runs of a version that is not there yet wait for the next check                                                                             |
| `the game cannot be started, its runs wait`                     | The kept game or the image is broken: delete `runs/games` and build the image anew                                                          |
| `no game for the image: ...`                                    | Build the player JAR, or name one with `MICROPOLIS_CHECKER_JAR`                                                                             |
| `there is no game to build the lists with`                      | `courier.sh` runs outside the image without `MICROPOLIS_CHECKER_GAME`                                                                       |
| `<id>: the replay accepted a run that cannot be read here, ...` | The release of the run knows more than the image: [build a new one](#a-new-image)                                                           |
| `<id>: DAMAGED`                                                 | The run ended its JVM twice without a verdict and is refused                                                                                |
| `the lists cannot be built`                                     | The line before says why: the key is not in PKCS #8 form, or the state is damaged                                                           |
| `there are no entries`                                          | Right at the first publish only. Otherwise the folder is wrong or not mounted: do not set the variable, find the entries                    |
| `no state of the entries is complete`                           | Put a copy of a `state-<n>.json` with its `.sha256` back into `entries`. A broken state beside a complete one is left aside by itself       |

### Store all lists again

`courier.sh publish --all` builds every list anew from the entries, signs it, stores it and removes the files that no
list needs any more. It is for lists that were deleted or changed on the server, for a new key and after bringing back
an old version. On a computer, run one check with the variable:

```bash
MICROPOLIS_SCORE_PUBLISH_ALL=1 checker/check-scores.sh ~/scores/runs ~/scores/verdicts ~/scores/entries
```

In the cloud, start the courier once with it. The variable counts for this start only. Pause the [timer](#pause) and
wait until no job runs first, because a courier that finds another one running does nothing:

```bash
gcloud run jobs execute courier --region=europe-west1 --project=<project> --wait \
  --update-env-vars=MICROPOLIS_SCORE_PUBLISH_ALL=1
```

### Removed entries stay removed

The courier remembers the id and the day of each entry that a player removed, for 15 days, and leaves these out of
whatever it builds from. So an [old version](#bring-back-an-old-version) does not bring them back, as long as the
`removed-*` files stay: **never replace or delete them** when you restore. It also deletes the older states that hold a
removed entry at once. The status of such an entry says `REMOVED`, so that the game can forget its deletion key.

## The checker in the cloud

`checker/setup-cloud.sh <project>` creates in `europe-west1` what
[docs/HIGHSCORES.md](../docs/HIGHSCORES.md#the-checker-two-jobs-in-the-cloud-without-an-address) describes: the buckets
`<project>-runs`, `-verdicts` and `-entries`, the service accounts `courier`, `replay` and `scheduler`, the secret
`micropolis-score-key`, a network without a way to the internet, the image, the jobs `courier` and `replay`, the timer
`micropolis-checker` and a budget. It can be run again at any time: it creates and repairs only what is missing or
differs, asks before the first change (`--yes` does not ask) and changes nothing when all is in place. It does not
notice a job or timer changed by hand. It needs bash, `gcloud`, Docker, jq, tar, unzip and a built player JAR on your
computer. `MICROPOLIS_SCORE_SERVER` names another score server than the public one. Never run it for a project that
holds anything else: it takes the roles of the default account of Compute Engine away.

### Set it up

1. In the Google Cloud console, create a project of its own in your organization and link a billing account to it. Turn on
   sign-in with a second factor. Keep the names of project, organization and accounts out of the repository.
2. Sign in with `gcloud auth login`, as an owner of the project who may create budgets on the billing account.
3. Run `checker/setup-cloud.sh <project>`. Without a signing key it sets up everything but the courier and the timer.
4. Add the key yourself, from its file. It must be in PKCS #8 form (`BEGIN PRIVATE KEY`, [Keys](#keys)). The script
   never reads it, and it is never an argument of a command:

   ```bash
   gcloud secrets versions add micropolis-score-key --data-file=scores-private.pem --project=<project>
   ```
5. Run `checker/setup-cloud.sh <project>` again: now the courier and the timer are created.
6. In the console under **Billing, Budgets & alerts**, create a
   [spend cap](https://docs.cloud.google.com/billing/docs/how-to/budgets-spend-caps) of 1 euro a month for Cloud Run of
   this project; `gcloud` cannot. Create the budget there too if the script says that it could not.
7. **The very first publish**: submit a test run, then start the courier once by hand with the variable that allows to
   start without entries. For the project in use this was done on 2026-12-25. Never set it again, because publishing from nothing would empty all lists. Until this start,
   the starts of the timer that find a run end with `there are no entries`, which does no harm.

   ```bash
   gcloud run jobs execute courier --region=europe-west1 --project=<project> --wait \
     --update-env-vars=MICROPOLIS_SCORE_FIRST_START=1
   ```
8. Try that the replay reaches nothing it must not ([#1608](https://github.com/dheid/micropolis/issues/1608)): from a test
   job with the network and the account of `replay`, a connection to the internet, reading the secret and listing
   `<project>-entries` must fail. Delete the test job.
9. See that this processor is fast enough: publish the result of the largest city you have, start the courier by hand and
   look at the log of the job `replay`. Its last line names the seconds of the whole start (done on
   2026-12-25; do it again after a change of the processor or the limit). The game refuses a run after
   45 seconds (`TIMEOUT`), and an honest one should need less than 15. If not, raise `LIMIT` in `RecordCheck` and
   `MICROPOLIS_RUN_SECONDS` before the server opens, because the limit is part of each release of the game.

The log of each start is in the console under **Cloud Run, Jobs**; the messages are those of [After a
failure](#after-a-failure). A start by hand is `gcloud run jobs execute courier` as above, without the variable. A courier
that finds another one running ends at once.

### A new image

The image holds the scripts of the checker and the game that builds the lists. Build a new one

- after a change of the checker (`checker/`) or of the building of the lists (`BuildLists` and what it reads and writes),
- when a release brings something that the lists must read, such as a board, a scenario or a reason; until then its runs
  wait, the log names them and after 48 hours the sign of life is `bad`,
- every few months for current base images.

A new release needs no new image for the replay, which downloads it. From the root of a checkout that you trust:

```bash
./gradlew shadowJar
score-server/checker/setup-cloud.sh <project> --new-image
```

It takes the newest JAR of `build/libs`, or `MICROPOLIS_CHECKER_JAR`, builds the image on your computer, pushes it and
gives its digest to both jobs. Only the last two images are kept.

### A new key

The order in which keys replace each other is in [Keys](#keys). Add the new one as a new version of the secret, give its
number to the courier and [store all lists again](#store-all-lists-again), while the timer is paused:

```bash
gcloud secrets versions add micropolis-score-key --data-file=new-private.pem --project=<project>
checker/setup-cloud.sh <project> --key-version 2
```

Later runs of the script keep the version that the courier uses. Destroy the old version with
`gcloud secrets versions destroy 1 --secret=micropolis-score-key`: six versions are free.

### Pause

```bash
gcloud scheduler jobs pause micropolis-checker --location=europe-west1 --project=<project>
gcloud scheduler jobs resume micropolis-checker --location=europe-west1 --project=<project>
```

Runs wait on the server for up to 30 days.

### Move to a computer and back

The computer works on the same three folders. Pause the timer, wait until no job runs, and copy the buckets into empty
folders:

```bash
for f in runs verdicts entries; do mkdir -p ~/scores/$f && gcloud storage rsync --recursive gs://<project>-$f ~/scores/$f; done
```

Then check [on the computer](#set-it-up-on-a-computer), without `MICROPOLIS_SCORE_FIRST_START`, with a copy of the key.
Back, before the timer is resumed, what was finished on the computer has to leave the buckets too; the entries are only
added to:

```bash
for f in runs verdicts; do gcloud storage rsync --recursive --delete-unmatched-destination-objects ~/scores/$f gs://<project>-$f; done
gcloud storage rsync --recursive ~/scores/entries gs://<project>-entries
```

### The daily check and the sign of life

After each start that went through, the courier stores `lists/alive.json`, signed like a list: the time (ISO 8601, UTC)
and `good` or `bad`. It does not if the replay job cannot be started. The word is `bad` if one of these finds something:

- the check of the server: [`check-installation.sh`](#check-it-from-outside), and the signature of ten published lists
  chosen by chance. The first start of a day (UTC) makes it. One that said `bad` is made again at each later start until
  it says `good`, so that a short failure of the network does not last for the day.
- the [backup of the entries](#the-backup-of-the-entries), made after that check.
- every start: a run that was fetched more than 48 hours ago and is neither listed nor refused, so the replay fails or
  cannot keep up.
  The courier notes the time in `runs/<id>.fetched`.

What was found is in the log of the courier only, lines `FINDING`, and nowhere public. A finding stops no publishing.

### The watcher

`checker/watch.gs` runs in Google Apps Script, apart from the project of the checker, so that it also notices when that
is gone. Once a day it reads `lists/alive.json` and mails you if the file is missing, unreadable, older than 26 hours,
from the future or not `good`. The mail says only that something is wrong. It holds no secret. Set it up after the first
publish:

1. Open [script.new](https://script.new) with your own Google account and replace the code by that of `watch.gs`.
2. Under **Project Settings**, show the manifest file, and add to `appsscript.json` the only two rights it needs, to
   open an address and to send mail:

   ```json
   "oauthScopes": [
     "https://www.googleapis.com/auth/script.external_request",
     "https://www.googleapis.com/auth/script.send_mail"
   ]
   ```
3. Under **Project Settings, Script properties**, add `MAIL_TO` with your address.
4. Run the function `watch` once and allow these rights.
5. Under **Triggers**, add a time-driven trigger of `watch`, once a day.
6. Try it: with `ALIVE` changed to an address that does not exist, and with `OLDEST_HOURS` set to `0` (an old file),
   a run of `watch` must send a mail; unchanged it must send none.

### Bring back an old version

The bucket of the entries keeps a replaced or deleted file for 7 days, and Google brings a deleted version back for 7
more. Copy the old state under a number one higher than the newest, so that nothing has to be moved away, and leave the
`removed-*` files as they are. Entries that came after the old state are lost.

```bash
gcloud scheduler jobs pause micropolis-checker --location=europe-west1 --project=<project>
gcloud storage ls --all-versions --long "gs://<project>-entries/state-*.json"
# here: the newest state is state-20.json, the wanted one a version of state-12.json
gcloud storage cp "gs://<project>-entries/state-12.json#<generation>" state-21.json
sha256sum <state-21.json >state-21.sha256
gcloud storage cp state-21.json state-21.sha256 "gs://<project>-entries/"
```

Then [store all lists again](#store-all-lists-again), resume the timer and delete the two local files. A version that is
no longer listed may still be among the deleted ones: `gcloud storage ls --soft-deleted --long` shows them, and
`gcloud storage restore "gs://<project>-entries/state-12.json#<generation>"` brings one back.

### The backup of the entries

Versions do not help if the project or the account is lost. So the first start of a day, after the
[daily check](#the-daily-check-and-the-sign-of-life), sends an encrypted backup of the newest entries and the removals to
the score server, which another company runs. It replaces the one before and lies in `state/entries.gpg`, out of reach of
the web. The checker only knows a public GPG key, so neither the host nor somebody who breaks into the web space can read
it. If the backup cannot be made or kept, the sign of life is `bad`.

Set it up once, after the server has `backup.php`, with your own GPG key, whose private half you keep elsewhere than on one
computer. Without `backup-key.asc` no backup is made, and the log says so.

```bash
gpg --armor --export-options export-minimal --export <fingerprint> >backup-key.asc
gcloud storage cp backup-key.asc "gs://<project>-entries/"
```

After the loss, download `state/entries.gpg` in the file manager of the web space, set up a new project, unpack the
backup, upload it before the first start of the courier and [store all lists again](#store-all-lists-again):

```bash
mkdir entries && gpg --decrypt entries.gpg | tar -x -C entries
gcloud storage cp entries/* "gs://<project>-entries/"
```

What the backup does not know is lost: entries published after it stay on the server only as single files, to be deleted
by hand, and an entry that was removed after it was made comes back. Try once a year that you can decrypt it.

The server takes at most 6 MB, which is enough for about 40,000 entries (measured with made-up ones). A larger one is
refused with `413`, and the sign of life is `bad`.

### How long a removed entry stays in backups

At most 14 days: the courier drops it from the states at once, the bucket keeps the replaced files for 7 days, and
Google's soft delete for 7 more. Google applies such rules with up to about a day of delay. This rests on two things that
are yours to do:

- the checker runs: a request for removal waits while it does not;
- you keep no copy older than 14 days: the [backup](#the-backup-of-the-entries) is replaced every day, but if you stop the
  checker, delete the last one, `state/entries.gpg`. The same holds for folders that you copied to
  [a computer](#move-to-a-computer-and-back).

### Delete everything

Copy the entries first if you want to keep them. `gcloud projects delete <project>` removes the buckets, the secret, the
jobs, the timer, the network and the images; Google keeps a deleted project for 30 days. Delete the budget and the spend
cap under **Billing**, [the watcher](#the-watcher), `state/entries.gpg` on the server, and your copies of the entries and
keys. [Switching off](../docs/HIGHSCORES.md#switching-off) says what else ends the online lists.

## Test it

```bash
./test.sh
```

The test copies the server into a temporary folder, makes its own keys there, starts the server in PHP's own web server on
a free port of this computer and sends it requests with curl, right and hostile ones. Its parts are in `tests/`. It needs
PHP with OpenSSL, curl, git, gpg, jq, openssl and unzip. It builds the ZIP of `package.sh` from a repository it makes.
`shellcheck -a *.sh` checks all of its parts.

PHP's own web server reads no `.htaccess`, so the test also runs the server in Apache, in a container of an image that
[tests/apache.sh](tests/apache.sh) pins by digest, bound to this computer alone. The same container runs
`check-installation.sh` over HTTPS with a certificate authority of the test, against the server and against copies with
one hole each ([tests/installation.sh](tests/installation.sh)), and the daily check of the courier, also inside the image
of the checker ([tests/daily.sh](tests/daily.sh)). Without docker these parts are skipped, and the test says so; in CI that
is a failure. Nothing else is reached but what builds the image.

### Load test

```bash
SCORE_LOAD=1 ./test.sh
```

After the other checks of Apache it sends the container 2,000 junk requests, 50 at a time (without the header, with junk
behind it, and unsigned requests of a checker), and asks for a list again and again meanwhile. On a computer with 16
processors (2026-12-25) the junk was answered within 0.15 s and each list within 5 ms. A first burst into a new container
took 5 s, in which a list waited up to 4 s: Apache starts its processes one after the other, which a server in use has
done. All junk came from one address, so it measures refusals, not a flood from many senders.

### Test of the checker

The checker has its own test, because it needs the player JAR and a run that the current code records:

```bash
RECORD_CHECKER_RUN=1 ./gradlew shadowJar :micropolis-presentation-playtest:test --tests '*CheckerRunRecorderTest' --rerun
checker/test.sh ../build/libs/micropolis-*.jar
```

The first command runs in the root of the repository, the second here; give it one JAR. It plays the releases from a
folder, contacts no other computer and needs PHP, curl, jq, openssl, zip, unzip, a JDK and Docker
(`MICROPOLIS_SKIP_CONTAINER=1` leaves out the checks of the container).

`checker/test-cloud.sh` tests `setup-cloud.sh` against a fake `gcloud`, `cloud.sh` against a fake
of the APIs of Google, and `watch.gs` under Node with fakes (left out without Node, but not in CI). It needs no JAR, only
PHP, curl and jq, and the scripts it tests see no other programs than those of one folder,
so that no real `gcloud` can be reached. CI runs both
tests of the checker only when it changes (`.github/workflows/score-checker.yml`), because the first one needs the game;
`test.sh` above runs for every change of this folder (`.github/workflows/score-server.yml`) and needs no Java.
