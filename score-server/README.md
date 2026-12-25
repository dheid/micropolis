# Score server

Takes the runs that players publish to the online highscores, and their requests to remove them, and keeps them until the
checker fetches them ([#1593](https://github.com/dheid/micropolis/issues/1593)). What the data is for, who sees it and
what protects it is in [docs/HIGHSCORES.md](../docs/HIGHSCORES.md). It is PHP without libraries for ordinary web space
and shares no file with the [report server](../report-server/README.md), so that a change of one cannot open the other.

**It is not installed anywhere yet.** The requests of the checker
([#1601](https://github.com/dheid/micropolis/issues/1601)), the limits against floods
([#1602](https://github.com/dheid/micropolis/issues/1602)) and the installation
([#1603](https://github.com/dheid/micropolis/issues/1603)) are still to come, and it must not be opened without them.

## What it needs

PHP 8.2 or newer. Only the folder `public/` may be reachable from the web, over HTTPS; `src/` and `state/` lie beside it.
`post_max_size` must be at least `2M`, and PHP's `open_basedir`, if set, must include this folder, to which each script
narrows it first. It needs no configuration.

## The requests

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

### Answers

An answer has no content. `204` means taken, and `delete.php` answers it whether the id exists and the key fits or not,
so nobody learns which ids there are. `400` is a wrong field or form, `403` a missing header, `405` another method than
`POST`, `413` too large and `503` that the server cannot keep it now (the place in the code is in the error log of PHP,
never anything of the request). The scripts store and log no address of a sender; the web server itself may log requests,
as for every web page.

## What it keeps

Below `state/`, which only the account of PHP may read (folders `0700`, files `0600`). Each file is written under a
temporary name and renamed, so that it is there as a whole or not at all.

|             File             |                                                             Content                                                             |
|------------------------------|---------------------------------------------------------------------------------------------------------------------------------|
| `pending/<id>.json`          | A run that waits: the fields without `protocol`, `value` as a number, `moves` as sent and `day`, the date of its arrival in UTC |
| `deletions/<id>.<hash>.json` | A request for removal: `id` and `secret`; `<hash>` is the SHA-256 of the secret                                                 |

A request has a file for each secret, so that somebody who only knows the id, which is public, cannot replace the request
of the owner by one with a wrong key.

## Test it

```bash
./test.sh
```

The test copies the server into a temporary folder, starts it in PHP's own web server on a free port of this computer and
sends it requests with curl, right and hostile ones. It needs PHP and curl and reaches nothing else.
