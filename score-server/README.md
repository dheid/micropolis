# Score server

Takes the runs that players publish to the online highscores, and their requests to remove them, and keeps them until the
checker fetches them ([#1593](https://github.com/dheid/micropolis/issues/1593)). What the data is for, who sees it and
what protects it is in [docs/HIGHSCORES.md](../docs/HIGHSCORES.md). It is PHP without libraries for ordinary web space
and shares no file with the [report server](../report-server/README.md), so that a change of one cannot open the other.

**It is not installed anywhere yet.** The limits against floods
([#1602](https://github.com/dheid/micropolis/issues/1602)) and the installation
([#1603](https://github.com/dheid/micropolis/issues/1603)) are still to come, and it must not be opened without them.

## What it needs

PHP 8.2 or newer with OpenSSL. Only the folder `public/` may be reachable from the web, over HTTPS; `src/`, `state/` and
the [public keys](#keys) lie beside it. `post_max_size` must be at least `6M`, and PHP's `open_basedir`, if set, must
include this folder, to which each script narrows it first. PHP writes `state/` and `public/lists/`. It needs no
configuration.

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
`POST`, `413` too large and `503` that the server cannot keep it now (the place in the code is in the error log of PHP,
never anything of the request). The scripts store and log no address of a sender; the web server itself may log requests,
as for every web page.

## The requests of the checker

|                       Request                       |                  What it does                   |     Answer      |
|-----------------------------------------------------|-------------------------------------------------|-----------------|
| `GET work.php`                                      | Tells what waits                                | `200` with JSON |
| `GET run.php?id=<id>`                               | Gives one waiting run                           | `200` with JSON |
| `POST store.php` (`Content-Type: application/json`) | Stores and removes lists, finishes what is done | `204`           |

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

- A `path` must match `([a-z0-9-]{1,48}/){1,7}[a-z0-9-]{1,48}\.json` as a whole and lands below `public/lists/`. No path
  may occur twice, neither in one of `files` and `remove` nor in both.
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

### With the programs of the lists

`SplitRuns`, `VerifyRuns` and `BuildLists` work on files ([docs/HIGHSCORES.md](../docs/HIGHSCORES.md#the-lists)). Save
the answer of `run.php` unchanged as `<id>.submission.json`, and each entry of `removals` (its `id` and `secret`) as
`<id>.<SHA-256 of the secret>.removal.json`. The files of `lists/` and the paths of `remove.json` become `files` and
`remove`. `done.json` holds only ids: for each of them, name in `done.runs` the SHA-256 of its submission file, if there
is one, and in `done.removals` every request file of the id, whose name already holds the hash. What arrived after the
fetch has no file and so stays. Take these hashes before the files are deleted, which happens before `done` is sent.

### Answers to the checker

`400` for a wrong query or change, `403` for a missing or wrong signature, time or repetition, and while there is no
public key, `404` for no such run, `405` for the wrong method, `413` for a body that is too large (a `GET` has none) and
`503` as above. Refusals have no content.

## Keys

The checker signs its requests with its private key; the server knows the public one as `scores-public.pem` and a spare
one as `scores-public-spare.pem`, both in this folder. The game checks the lists with the same two keys
([docs/HIGHSCORES.md](../docs/HIGHSCORES.md#keys)). **Neither file exists yet**, so the server refuses every request of a
checker. Each pair is made once, outside the repository:

```bash
openssl ecparam -name prime256v1 -genkey -noout -out scores-private.pem
openssl ec -in scores-private.pem -pubout -out scores-public.pem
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

A request has a file for each secret, so that somebody who only knows the id, which is public, cannot replace the request
of the owner by one with a wrong key. A repeated request keeps the file it has.

The lists lie in `public/lists/`, which the web server reads (folders `0755`, files `0644`).

## Test it

```bash
./test.sh
```

The test copies the server into a temporary folder, makes its own keys there, starts the server in PHP's own web server on
a free port of this computer and sends it requests with curl, right and hostile ones. Its parts are in `tests/`. It needs
PHP with OpenSSL, curl, jq and openssl and reaches nothing else. `shellcheck -a test.sh` checks all of its parts.
