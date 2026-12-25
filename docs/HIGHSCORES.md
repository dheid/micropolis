# Online highscores: privacy and security

How results get from the game into a public list, which data that takes, and what protects it
([#188](https://github.com/dheid/micropolis/issues/188)). The issues of the milestone
[Highscores](https://github.com/dheid/micropolis/milestone/19) build it as the maintainer approved it here, and a change
that contradicts this document changes it first. **Nothing is online yet.** Of the way of a score there are the
[check of a run](#the-check-of-a-run), the [building of the lists](#the-lists), the part of the web space that takes
runs and requests for removal and answers the requests of the checker, and the scripts of the checker, which run on a
computer with Docker or [in the cloud](../score-server/README.md#the-checker-in-the-cloud). Neither is installed, and
there is no public key yet. The game can [publish a result](#what-the-game-keeps-and-sends) once it is built with such a
key, and shows nothing of it without one. It also [reads the lists](#what-the-game-reads) and shows them in the window
of the highscores. The local highscores need none of it and work offline.

## Goals

1. Nobody can break in and gain something, and nobody can easily put the lists out of action. If it happens all the
   same, the damage is small and repaired quickly.
2. A list shows only results that were really reached under the rules of the game.
3. Players give away as little as possible, know what it is before they send it, and can take it back.
4. The game never needs the lists: without a connection everything else works as before.

## The way of a score

```text
game ── run ──► web space ◄── fetches runs, stores signed lists ── checker
  ▲              (letter box and shelf)                    (replays, builds, signs)
  └── signed lists ──┘
```

1. The player presses **Publish** for one result, after seeing everything that is sent. The game sends the run to
   `https://micropolis-scores.daniel-heid.de/`.
2. The **web space** checks the form of the fields and keeps the run. It computes nothing.
3. The **checker** fetches the run, plays its moves again with the released game and takes the value from this replay,
   never from the submission. It builds the lists, signs them and stores them on the web space.
4. The game reads the lists as static files and shows them only if the signature is right.

### The web space: a letter box and a shelf

The server is an application of its own in `score-server/` (maintainer decision of 2026-12-24) and shares no file with
`report-server/`. It is PHP without libraries, login, administration page, database or scheduled task.

- **It holds no secret.** It knows only the public key of the checker. Whoever breaks in finds no password or token of
  the lists and cannot make a list that the game accepts.
- It accepts requests of the checker only with a signature over method, script with its query, time and content. The time
  may differ by at most 300 seconds and must be later than that of the last request, so a recorded request is worthless.
- Every field must match a full pattern before anything else happens. File names are made only from checked ids and
  hashes, files of the checker always end in `.json` and stay below `lists/`, and no script is ever executed there.
- Code that turns data into commands does not occur: no `eval`, `unserialize`, `exec`, `include` with a variable, upload
  field or request to another server. A test looks for them.
- It refuses a flood cheaply and fills no disk: [limits](../score-server/README.md#limits) for each sender, for a day, for
  what waits and for the size of the files, and a switch that closes publishing. Nothing that the checker signed is
  refused by them.
- `open_basedir` is narrowed to the folder of the server first. Other sites may share the web space and its system user,
  so this is one more wall and not the only one; that is why nothing worth stealing lies there.

### The checker: two jobs in the cloud, without an address

The checker is a container that runs as [Cloud Run jobs](https://docs.cloud.google.com/run/docs/create-jobs) of Google
(maintainer decision of 2026-12-24). A job starts by a timer every six hours, does its work and ends. It does not listen
for requests, so there is nothing to connect to from outside, and no server whose system needs updates.

The work is split, so that the part that reads data of strangers knows nothing worth stealing:

|             |                       `courier`                       |                     `replay`                     |
|-------------|-------------------------------------------------------|--------------------------------------------------|
| Does        | Fetches runs, builds and signs the lists, stores them | Plays the moves again and writes verdicts        |
| Reads       | Submissions as opaque files, verdicts strictly        | The moves                                        |
| Signing key | Yes, from the Secret Manager                          | No                                               |
| Network     | Web space, releases of the game, Google               | Only the interfaces of Google, not the internet  |
| Runs        | Only programs of its image                            | The releases of the game that it downloads       |
| Storage     | All three buckets                                     | Reads `runs`, writes `verdicts`, never `entries` |

- A run consists of data only; no code of a player is ever executed. The replay can write only the verdicts and its own
  memory, which is gone when it ends, and memory and time are limited.
- Each job has a service account of its own with only these rights. No key of a service account is ever made or
  downloaded, and GitHub has no access to the project.
- Nothing downloaded runs with the key. The courier builds the lists with the game in its image, which the maintainer
  builds from the maintainer's own checkout, without music, sounds, pictures and native libraries. A release that the
  courier downloads is only checked against its sum, listed and stripped there, and runs only in the replay.
- The project is one of its own in the Google organization of the maintainer, apart from everything else in it. Signing
  in needs a second factor.
- Everything is stored in Belgium (`europe-west1`).
- The buckets are mounted as folders, without a cache of what is in them. Runs and verdicts are deleted after 30 days,
  the games that the courier keeps are not.
- The courier gets 2 GiB and 15 minutes, the replay 1 GiB and 10 minutes, both 1 vCPU, one task and no repetition. The
  replay ends by itself after 540 seconds, and the courier publishes what was decided even if the replay fails. A courier
  that finds another one running ends, because a mounted bucket knows no lock.
- A run is usually checked within a day. The dialog says so, and nobody has to wait for it to go on playing.
- [Setting it up, running and ending it](../score-server/README.md#the-checker-in-the-cloud) is in the README of the
  server.

**Costs**: the [free tier](https://cloud.google.com/run/pricing) has 240,000 vCPU-seconds and 450,000 GiB-seconds of
jobs a month (read on 2026-12-25; it is taken off at the prices of the cheapest regions, to which Belgium belongs). The
limits of the jobs are chosen so that even a flood stays below:

|                            |        vCPU-seconds        |            GiB-seconds             |
|----------------------------|----------------------------|------------------------------------|
| A day, four starts at most | 4 × (15 + 10) × 60 = 6,000 | 4 × (15 × 2 + 10 × 1) × 60 = 9,600 |
| 30 days (31 days)          | **180,000** (186,000)      | **288,000** (297,600)              |
| Free a month               | 240,000                    | 450,000                            |

A start is billed from its beginning to its end and at least for a minute. A start with nothing to do takes only the
courier, and the replay is not started. Starts by hand count too. What does not fit waits for the next start. A change of
the timer or of a limit needs this calculation again. The free tier counts for the whole billing account, so other jobs on
it would share it. Also free for the whole billing account are three timers of Cloud Scheduler, six versions of secrets
and 0.5 GB of images; an image of the checker has about 125 MB, compressed. The storage of a few hundred megabytes may
cost some cents a month, because free storage exists only in the USA. A [spend
cap](https://docs.cloud.google.com/billing/docs/how-to/budgets-spend-caps?hl=en) for Cloud Run and a budget with notices
for the whole project are the second line; the cap acts with a delay.

**The way out**: the scripts only know folders, so the same container also runs on any computer with Docker, there with
`--network none` for the replay. If Google ends the free tier, which it may do with 30 days' notice, or the project is
lost, the maintainer's computer takes over. Nothing changes for the game or the web space.

**Why not GitHub Actions?** The [terms of
GitHub](https://docs.github.com/en/site-policy/github-terms/github-terms-for-additional-products-and-features#actions)
allow Actions only "to develop and test your application(s)" and name use "as part of a serverless application" as not
allowed; a violation may cost the account, and with it the project. Besides, others can read logs and artifacts of a
public repository.

### Keys

- ECDSA P-256 with SHA-256, because the JDK, Android, PHP and OpenSSL all have it, so no library is needed.
- Requests and lists are signed with different first lines, so a signature for one is never valid for the other.
- The signed content names its own path and its time. The game refuses a list in the wrong place and one that is older
  than the list it already has.
- The game and the server know **two** public keys. The private key of the second is kept offline, apart from the
  checker. If the first is stolen or lost, the second takes over without locking out older versions of the game.

## The map of the week

Every week has one map that is the same on every computer, so that its results can be compared without a network. All
of it follows from the date.

- **Week**: the ISO 8601 week of the current date in UTC, written as `2027-W03` (week-based year, then the week with
  two digits). It begins on Monday at 00:00 UTC. The first week is `2026-W52`.
- **Seed**: take the SHA-256 digest of the UTF-8 text `micropolis-weekly-<week>-<try>`, for example
  `micropolis-weekly-2027-W03-0`, where `<try>` is a decimal number from 0 to 19 without leading zeros. The seed is the
  first eight bytes of the digest, read as a signed big-endian 64-bit integer.
- **Try**: the first try, counting up from 0, whose generated map has at most 45 % water, the share rounded to a whole
  percent (`TerrainShares`). If none of the 20 tries has, the seed of try 19 is taken. Checking this takes the map
  generator of the game.
- **Difficulty**: the week number modulo 3 (0 easy, 1 medium, 2 hard).
- **Rules**: the modern mode with its starting rules; disasters are off at the founding, and the player may switch them
  on.

A run on such a map has the start `WEEKLY`. It enters one result, the points at the end of its tenth year, on the board
of its week, also when it is finished weeks later. The city file does not store the week: the game finds it by comparing
the seed of the run with the seeds of all tries of each week from the current one back to the first. A run whose seed
belongs to no week, or whose difficulty or mode is not the one of its week, enters no board.

## What the replay proves

It proves that these moves reach this result with this simulation number (`SimulationVersion`), which most releases of
the game keep. It does **not** prove who played, or that no program chose the moves. That cannot be excluded without
spying on players, so the rules and the page about privacy say it openly. Results with aids and results of different
modes or levels have boards of their own or stay local.

The replay (`micropolisj.gameplay.replay`) founds the city as the game does, makes the moves at their frames and computes
the run itself. It refuses a move that no player can make or that the city does not offer at that moment, a run of more than 60 years and a city opened again that is
not the one the moves lead to. The hash of that city leaves out the goals, the header with a name and the run, so that a
record holds none of them.

The game writes the moves down while it is played (`MoveRecorder`, client package `score.recording`). A new way for the
player to change a city, or to make it draw from chance, needs a move of its own or a call of an existing one, else the
replay of such a run gives another city. The options need no call, because the recorder reads them from the city, and
it closes the log by itself when the city goes back in time. The budget window gets the budget through
`MoveRecorder.noting`, the key word runs through `notingKeyword`, and `TimeTravel` notes every checkpoint it captures of
the played city, because a capture draws a new seed. The moves are kept next to
the city file and go on when it is opened again (`KeptMoves`, [SAVE_FORMAT.md](SAVE_FORMAT.md#moves-file)); the number
of the simulation (`SimulationVersion`), not the version of the game, decides whether they still can. Whoever only looks at a copy of the city, as the building preview
does, uses `CityCheckpoints.captureForCopy`, which draws nothing.

The stored runs of `micropolis-presentation-playtest` (`src/test/resources/runs`) guard that a change of the
simulation does not silently change old results: `StoredRunsTest` replays a ten-year town and a won scenario with two
reloads and compares the city and the points with `expected.properties`, and checks that the records hold the number
of `SimulationVersion.CURRENT`. A change that gives other results fails with a message that says what to do. If the
change was not meant, undo it. If it was, raise `SimulationVersion.CURRENT` by one and record the runs anew with
`RECORD_RUNS=1 ./gradlew -p micropolis-presentation-playtest test --tests '*RunRecorderTest' --rerun`, which writes
the records and the expected values into that folder and never runs in a normal build. The pull request then says that
runs under way can no longer be published and that earlier results are not comparable.

## The check of a run

`micropolisj.presentation.playtest.verify.VerifyRuns` of the player JAR replays submitted runs. It needs no network, no
display and no key, and writes only into the folder it is given:

```bash
java -cp micropolis.jar micropolisj.presentation.playtest.verify.VerifyRuns [--max-seconds=<n>] <folder>
```

A submitted run is two files whose name is a UUID in lower case; other files, folders and symbolic links are left alone.

- `<id>.json`, at most 4 KiB: `board`, written as in the score file of the game, and `value`. No other member is taken
  and none may be missing.
- `<id>.moves`: the run as `MoveCodec` writes it, without the header of the
  [moves file](SAVE_FORMAT.md#moves-file), at most 1 MiB. It holds the simulation number.

For each run without a verdict the program writes `<id>.verdict.json`. The value and the facts are those of the replay
at the moment of the result, for example at the end of the tenth year, however long the run goes on; the game's own
list keeper watches the replayed city (`RunWatcher`), so both agree. The facts leave out the version of the game,
because the checker knows only its own. Nothing of the submission is copied.

```json
{"accepted":true,"value":1554,"facts":{"population":2280,"rating":682,"taxRate":7,"aids":[]}}
{"accepted":false,"reason":"VALUE_DIFFERS"}
```

|      Reason       |                                                                            The run                                                                             |
|-------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `DAMAGED`         | A file is missing, too large (`.json`) or cannot be decoded, or its check failed in an unexpected way; the checker also refuses a run that ended its JVM twice |
| `TOO_LONG`        | The moves are larger than 1 MiB or last more than 60 years                                                                                                     |
| `IMPOSSIBLE_MOVE` | A move that no player can make, or moves that do not lead to what the record says happened                                                                     |
| `VALUE_DIFFERS`   | The replay gives another value, or never reaches the board                                                                                                     |
| `WRONG_START`     | The start does not fit the board: scenario, difficulty, mode, starting rules, map of the week, or a week to come                                               |
| `AIDED`           | The result used an aid, or the board asks for aided results, which the lists do not take                                                                       |
| `OTHER_VERSION`   | Another simulation number than the checker's; the courier also refuses a version that is no release or too old                                                 |
| `TIMEOUT`         | The replay took more than 45 seconds                                                                                                                           |
| `CLOSED`          | A map of the week that was sent more than seven days after its week; only `BuildLists` gives this                                                              |
| `DUPLICATE`       | The list of this board holds the same record already; only `BuildLists` gives this                                                                             |

With `--max-seconds` no new run starts after that time and a run that is being replayed then stops without a verdict,
to be tried at the next start; so does a run whose files cannot be read or whose verdict cannot be written. An existing
verdict is never computed again. The exit code is 0 if every run has a verdict, 2 if runs are left and 1 if the
arguments or the folder cannot be used or the program failed. The log names only ids and reasons.

## The lists

Two programs of the player JAR, in the package of `VerifyRuns`, turn what the server holds into the lists. Both open no
connection; fetching and storing is the work of the courier
([score-server/README.md](../score-server/README.md#the-checker)), which runs the `BuildLists` of the game in its image
and never one of a release. So the image needs to be built anew when the lists have to read something new ([A new
image](../score-server/README.md#a-new-image)).

```bash
java -cp micropolis.jar micropolisj.presentation.playtest.verify.SplitRuns <submissions>
java -cp micropolis.jar micropolisj.presentation.playtest.verify.VerifyRuns <submissions>
MICROPOLIS_SCORE_KEY=<key file> java -cp micropolis.jar micropolisj.presentation.playtest.verify.BuildLists \
  --submissions=<submissions> [--verdicts=<verdicts>] [--entries=<entries.json>] --out=<empty folder>
```

The folder of submissions holds what the courier fetched, under these names. Other files and symbolic links are left
alone.

- `<id>.submission.json`: a run as the server stores it. It has the fields `id`, `key` (SHA-256 of the deletion key),
  `game`, `board`, `value`, `name` (`<adjective>-<noun>-<number>`), `platform`, `country` and `group` (both may be
  missing), `day` (of the server, `yyyy-mm-dd`) and `moves` (Base64 with the URL alphabet).
- `<id>.<SHA-256 of the secret>.removal.json`: a request for removal with `id` and `secret`.

`SplitRuns` writes `<id>.json` and `<id>.moves` of each usable submission for `VerifyRuns`, which puts its verdicts into
the same folder. `--verdicts` names another folder of them. Both programs read a submission with the same parser, so the
board that is replayed is the board that is listed.

The **path of a board** is `<category>/<subject or none>/<mode>/<level>`: the names in lower case with `_` written as
`-`, for example `after-10-years/none/modern/medium`, `race-to-100-000/none/classic/hard`,
`scenario/san-francisco/modern/easy` or `weekly/2026-w52/modern/medium` (`BoardPath` of the client).

### What BuildLists does

1. Takes each submission with a verdict. Value and facts come from the verdict, the rest from the submission. Of the
   facts, no text goes into a list but the name of a city problem that the game knows. A submission that cannot be read
   may be of a newer game than the image: the replay, which is the game of the run, says what becomes of it. A refused
   one gets the reason of the replay; one that the replay accepts waits, the log asks for a new image and after 48 hours
   the sign of life is `bad`. Without a verdict it waits for one, or is refused as `DAMAGED` if it names no game. A run
   with no or a damaged verdict waits, and the courier deletes a damaged one, so that the run is checked again. A
   submission with the id of an entry is finished and changes neither the entry nor its status, because ids are public.
   A record that an entry of its board holds already is refused as `DUPLICATE`, whatever id it comes under; the checker
   keeps a hash of the record for that, which is in no list.
2. Then applies the requests for removal: an entry, or a run that just came in, goes if one of the requests for its id
   has its key. Wrong ones are ignored. All are finished, except that a run that still waits is not reported as
   finished by a request that does not fit, because the server would delete it. The status of a removed run then says
   `REMOVED`, and so does that of an id of which the checker holds nothing; because anyone can ask to remove any id, at
   most 5,000 of those are noted at a time.
3. Orders each board by points from the highest, races from the shortest; equal values by the earlier day, and on one
   day the run that came in first.

The output folder gets:

|          File          |                                                        Content                                                        |
|------------------------|-----------------------------------------------------------------------------------------------------------------------|
| `lists/...`            | Only the signed files that changed                                                                                    |
| `remove.json`          | JSON array of the paths that the server has to delete                                                                 |
| `done.json`            | JSON array of the ids whose submission or request is finished                                                         |
| `entries.pending.json` | All entries, for the case that storing fails: it counts every file that was to change as unknown, so it is sent again |
| `entries.json`         | All entries, statuses and the hashes of the files on the server, for the case that storing worked. It is written last |

The courier first saves `entries.pending.json` as the file of all entries, then stores `lists/` and removes the paths of
`remove.json`, then saves `entries.json`, then deletes the submissions, records and **verdicts** of the ids in
`done.json`, and only then reports these ids to the server. The other way round an id would be free on the server while
its old verdict is still there, and another run sent with this id would be listed with it. Only the courier keeps these
files, each state of the entries under a new number with its SHA-256 in a second file, so that a half written one is never
read; a run without `--entries` starts with no entry, so a state that cannot be read ends the courier instead. The exit code of `BuildLists` is 0 if everything is
written and 1 if the arguments, a folder, the key or the file of entries cannot be used; then nothing is written and the
file stays as it is. `SplitRuns` ends with 0, also if it left out a damaged submission, and with 1 if the argument or
the folder cannot be used.

### The files on the server

A board has its lists in `<board>/<span>/<group>/`:

- **Span**: `all`, the quarter (`2027-q1`) and the week (`2027-w03`) of the day of submission. A map of the week has
  only its own week.
- **Group**: `everyone`, `platform-desktop` or `platform-android`, `country-de` and `group-<first 32 digits of the hash
  of the code>`.
- `summary.json`: `count`, `percentiles` (101 values, at 0 to 100 percent of the list from the best one, nearest rank)
  and `pages` (first and last value of each).
- `page-<n>.json`: 100 `entries` each with `rank`, `id`, `name`, `value`, `day`, `platform`, `country`, `version` and
  `facts`.

`status/<id>.json` says for 30 days whether a run is `LISTED`, `REFUSED`, then with `reason`, or `REMOVED`. Every file
holds its own `path` and `updated`, the time of the run that changed it, and unchanged files are not written again. A
list has no largest size: it grows with the entries, and so does the number of spans.

### Signature

A file on the server is `{"content": "<JSON as text>", "signature": "<Base64>"}`. The signature is ECDSA P-256 with
SHA-256 in DER form over the line `micropolis-scores-list`, a line feed and the content in UTF-8 (`ListSignature`,
client package `score.online`). A reader takes the content only if one of its public keys fits and `path` is the one it
asked for.

`MICROPOLIS_SCORE_KEY` names a file with the private key in PEM form (PKCS #8, `BEGIN PRIVATE KEY`); it is never an
argument and never logged. Make a pair with:

```bash
openssl genpkey -algorithm EC -pkeyopt ec_paramgen_curve:P-256 -out scores-key.pem
openssl pkey -in scores-key.pem -pubout -out scores-key.pub.pem
```

## What the game keeps and sends

The client package `score.publishing` sends and `score.sharing` decides what the window of the highscores says and
asks. No call happens at the start of the game or by itself, and the game never asks or hints that a result could be
published. A removal is only sent after a press of the player, or for a worse result of the same board (below).

**No key, no publishing.** The build copies `scores-public.pem` and `scores-public-spare.pem` from `score-server/` into
the game, where there is one copy of them in the repository (`OnlineKeys`). Without a readable key there is no button,
no state and no request; a damaged file counts as missing and is named in the log.

**The dialog.** **Publish…** in the details of a result shows the result as others will see it, with another name by lot
and the country (at first not stated) to choose, the rest of what they see behind a button that unfolds it, then what is
sent besides, as in the table [Data](#data), and a link to the privacy policy. Once the server has taken the result, only
that is left in the dialog. Nothing is sent before **Publish**, which is neither preselected nor reached by Enter or Escape.
Where a result cannot be published, a sentence says why instead of the button. A result that is waiting, listed or
refused is not offered again, because a second publication would make a second entry.

**The record.** When a result enters a list, the game writes the record of the run as it stands to
`scores/<run id>-<category>.moves` in its folder (`RecordAtMark`, `KeptRecords`), because the city goes on changing and
only this file still gives the value of the entry. A run whose log was closed gets an empty
`scores/<run id>-<category>.closed` instead. Results with aids get neither. Both files go when their entry leaves the
list. At most 50 records are kept: the oldest one that was never sent goes first, then the oldest of which the server
has answered or will not answer any more, then the oldest of which the answer is not known or still to come.

**No parcel** is made, and the reason told (`NotSent`), for a city with mods (`MODS`; nothing marks a city with them
yet), a result with aids, a run with a closed log, a result without a record (every result from before this was built),
a game that is not a release (`x.y.z`), a record larger than 1 MiB, and if the deletion key cannot be written to disk.

**Sending** (`Publisher`, `HttpScoreService`). Each publication gets a new random id and a new deletion key of 32 random
bytes as 64 hex digits; the field `key` is the SHA-256 of that text. Both are written to `scores.json`
([format](SAVE_FORMAT.md#highscore-file)) **before** the request leaves, so that a run that may be on the server can
always be taken back. The publication is `UNCONFIRMED` until the server answers `204`, then `TAKEN`. Sending the same
result again while it is unconfirmed uses the same id and key. They are forgotten only when the server refuses the first
attempt. They stay when the entry is removed or pushed out of its list, because the run may still be on the server.

`204` answers `TAKEN`, `400`, `403`, `405` and `413` answer `REFUSED`, no connection or no answer in 30 seconds
`OFFLINE`, and everything else, redirects included, `TRY_LATER`. The status of a run is read from
`lists/status/<id>.json` and shown only if its signature is right; no file there means that it is being checked.

The address is `https://micropolis-scores.daniel-heid.de/`; the system property `micropolis.scoreServer` names another
one, which must use HTTPS unless it is this computer. No redirect is followed, the user agent is always `Micropolis`,
and the log holds neither keys nor names.

**States.** `scores.json` holds the state of each publication ([format](SAVE_FORMAT.md#highscore-file)) and the day it
was sent. When the window of the highscores is shown, the game asks for the state of those without a final answer, one
after the other and at most 20 at a time, the oldest first; without any such publication it asks nothing. A final answer
is written down, because the server keeps a status for only 30 days: `LISTED`, `REFUSED` with its reason, or, 35 days
after sending without either, `UNANSWERED` ("no longer known"). An unconfirmed one older than that is not asked any more.

**Taking back.** **Remove From the Internet…**, in the menu **More** of a published result, is offered for a result that is listed, taken and being checked, of which
it is not known whether it arrived, or that is "no longer known", not for a refused one. A question names the result and
says that the local one stays. When the server answers `204`, the publication becomes `REMOVING` ("being removed"), and
`sent` is the day of this request; on any other answer nothing changes and a sentence says why. The id and the key stay in
`scores.json` until the signed status of the run says `REMOVED`, asked like the other states, and only then is the
publication forgotten. A status that is missing (`404`) says nothing: the server drops each after 30 days, and may lose
a request before the checker has seen it, so the game keeps the key. While the status still says listed, the
row keeps saying "being removed"; after 35 days the button is offered again. After the publication is forgotten the
result can be published again, with a new id and key, if its record still exists. A result is not offered for publishing
while a better or equal one of the player on the same board is listed or being checked, because it would be removed again,
and a sentence says why. One request runs at a time, and the buttons are off meanwhile.

**Removing from the local list** a result that is published asks with three answers: remove both, only here, or cancel,
which is preselected. "Only here" keeps the publication and its key in `scores.json`, so **Remove All My Published
Results…** still reaches it. That button is in the settings next to the update check, is shown only while there is
something to remove, asks with the number, sends the requests one after the other (it stops when the server cannot be
reached) and says how many are being removed and how many failed.

**The key on paper.** **Copy the Key** in the same menu copies one line with the id and the deletion key, with which the entry can still
be removed from another computer, by writing to the address in the privacy policy. The key is never shown on the screen
and never logged.

**One result per player and board.** Once a publication is listed, the game asks the server to remove the player's
other publications on that board that are not better (`OnePerBoard`), and a new one that is worse than a listed one.
Nothing is removed before the better result is in the list, so a refused one removes nothing. A request that fails is
made again the next time the window is shown. These removals become `REMOVING` too; such a publication is neither asked
again nor counted as the listed one.

## What the game reads

The client package `score.reading` reads the lists for one window at a time (`OnlineBoard`); it draws nothing. It asks
only while the setting `online_scores` is on and the window is open, and while the setting is off it shows no copy
either. A game built without a key has no lists.

**The window** of the highscores has a second view, **All Players** (`score.comparing`), and opens with the own results.
The setting is off at first: until then the view says what is loaded from where and offers the button that switches it
on; the settings have the same switch. Nothing is asked while the own results are shown or by a timer, and a change of a
choice asks for one list. The player chooses the time span (quarter, week, all time) and the group (everybody, desktop,
Android, a country and, for its members, the group of friends), which the game keeps; the country chosen for reading
never changes the one that is published.
Results with aids are never in the online lists. The own result is the best one without aids of the local list on the
board.

**A group of friends.** **My Group…**, the last entry of the choice of a group and a button before the lists are allowed, starts, joins and leaves one group at a time, none of which sends
anything (`GroupModel`). The game makes the code (`GroupCode`): 80 random bits and a check character in Crockford's
Base32, written in groups of four; any other text is refused before a request. The code is kept in the settings so that
it can be shown, and only the SHA-256 of its 17 characters, capitals without hyphens, leaves the computer: as the field
`group` of a result published while in the group, and as the folder of its list when that list is looked at. A result
that waits for another request keeps the group of the press. Leaving forgets the code and removes nothing that was
published.

**The request** is a `GET` of `lists/<board>/<span>/<group>/<file>` without parameters, cookies or anything that tells
players apart; redirects are not followed. It waits 5 seconds for the connection and 10 seconds for the file, and reads
at most 256 KiB. Only the summary, the first page and the page with the value of the own result are asked for, and the
next page where the rows around that result cross the border of a page, or where equal values go on and the own
publication is not yet found (at most four more).

**Which file counts**: it is signed with one of the two keys, names its own path, holds only values a list can hold
(`ListFiles`), and its `updated` is not older than that of the copy, so that nobody can bring back an older list. A
country that Java does not know is left out of its row, because the server takes any two capital letters and one such
entry must not hide a whole page. An `updated` in the future is taken as it is: only the holder of a key can make one,
and the copy that then refuses the real lists is gone after 14 days.

**The copies** are kept in the folder `online-lists` of the game, as received and checked again when read. One that is
younger than five minutes is not asked for again. Another is shown at once with its date and replaced when the server
has answered; if that fails, it stays, with the reason. A file the server does not have (`404`) is an empty list, and
its copy is deleted, because the last entry may have been removed; only when that copy was written is kept, as long as
a copy would be, so that no older list is taken afterwards. For the same reason no copy older than 14 days is
shown or kept. All copies together take at most 5 MB, the oldest go first.

**The own result** is found by the id of its publications, and otherwise stands where its value would; equal values
share the best rank, as in the local list. The files of a list may come from different runs of the checker. Then the
pages say which rank a row has, the summary says how many entries there are, the share of the own result follows from
its place and that number, and the percentiles of the summary count only while the page with the value is missing. A
share is told from 20 entries on.

## Data

All data belongs to a random id, not to an account. The game asks for no name, email address or age, and there is no
free text that somebody would have to moderate. A stable public name can still tell results of one player apart from
others, so all of it is treated as personal data.

|           Data           |                         What for                         |             Who sees it              |              Deleted               |
|--------------------------|----------------------------------------------------------|--------------------------------------|------------------------------------|
| `id`, random             | Finds the entry again                                    | Everybody                            | With the entry                     |
| `name`, three numbers    | The public name from words of the game, chosen by lot    | Everybody                            | With the entry                     |
| `board` and `value`      | The result; the value in the list comes from the replay  | Everybody                            | With the entry                     |
| Day of the submission    | Lists of a week or quarter                               | Everybody                            | With the entry                     |
| `game`, version          | Tells which release sent it                              | Everybody                            | With the entry                     |
| `platform`               | List for desktop or Android                              | Everybody                            | With the entry                     |
| `country`, optional      | List of a country; empty until the player chooses one    | Everybody                            | With the entry                     |
| Facts of the run (#1579) | Shows how the result was reached; computed by the replay | Everybody                            | With the entry                     |
| Hash of the record       | One run is listed once                                   | Nobody, it stays with the checker    | With the entry                     |
| `group`, optional        | SHA-256 of the code of a group of friends                | Whoever knows the code; the operator | With the entry                     |
| `key`                    | SHA-256 of the deletion key, proves who may delete       | The operator                         | With the entry                     |
| `moves`                  | The moves of the run for the replay                      | The operator                         | After the verdict, at most 30 days |
| `protocol`               | Form of the request                                      | Nobody, it is not kept               | At once                            |
| State of the check       | "In the list", "removed" or "refused" with the reason    | Whoever knows the id                 | After 30 days                      |
| `secret`, when deleting  | The deletion key itself                                  | The operator                         | After the deletion                 |
| Address of the sender    | Limit against floods, only as a hash with a random key   | Nobody                               | After an hour, with the next write |

The server and the lists write a **board** as a path, `<category>/<subject>/<mode>/<level>`: the names of
`ScoreCategory`, `GameMode` and the level (`easy`, `medium`, `hard`) in small letters with `-` for `_`. The subject is
the scenario in the same spelling (`san-francisco`) for `scenario`, the week (`2027-w03`) for `weekly` and `none` for all
others, for example `after-10-years/none/modern/medium`, `race-to-100-000/none/classic/hard`,
`scenario/san-francisco/modern/easy` and `weekly/2026-w52/modern/medium`. Results with aids are never sent, so the path
does not name them.

"The operator" includes the companies that work for them: the host in Germany for the web space, Google in Belgium for
the checker. The web server of the host may log requests with their address, as it does for every web page; the scripts
log none. The moves contain no names, no paths and no time of day. City names stay on the player's computer.

**Deleting**: the game keeps the deletion key and offers **Remove From the Internet…** for each published result. A run
that still waits is deleted at once. An entry leaves the lists with the next run of the checker, usually within a day,
and the backups after 14 days. Whoever lost the key writes to the operator and names the id.

**Asking first**: reading the lists is a setting that is off at first. Publishing is a decision for each result. Nothing
is sent in the background, and no message asks for it.

**Groups to compare with** are everybody, a country, the platform and friends with a common code. There are no age
groups, because they would need the age of players, children included.

## Threats and answers

|                      Threat                      |                                                                  Answer                                                                  |                                                                                                                                 What remains                                                                                                                                  |
|--------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| A changed value                                  | The value comes from the replay                                                                                                          | Nothing known                                                                                                                                                                                                                                                                 |
| A program that plays                             | None; the rules say it                                                                                                                   | Such results can be in the lists                                                                                                                                                                                                                                              |
| One run listed many times                        | A record is listed once on its board                                                                                                     | A similar result can be listed again                                                                                                                                                                                                                                          |
| A hostile run (huge, endless, damaged)           | Limits before memory is allocated, strict reading, fuzz tests, 45 seconds per run, a job without key and internet                        | With a hole in the JVM: wrong verdicts and a look at the runs that wait. They would be signed until somebody notices                                                                                                                                                          |
| Code running in the replay in the cloud          | No key, no entries, no internet; the network has no NAT                                                                                  | The metadata server gives it the token of the `replay` account for up to an hour: read the waiting runs, forge, change or delete verdicts. It can reach all interfaces of Google and resolve names, so it could carry runs or the token out that way                          |
| Hundreds of runs that need the full 45 seconds   | 500 waiting runs at most; runs that were never tried come first                                                                          | A replay does about eleven such runs a start, forty-four a day, so **honest runs behind them can wait for about eleven days**; a sender who fills the queue again and again can hold them up beyond the 30 days for which a run is kept, without anyone knowing who sent them |
| Forged or repeated requests of the checker       | Signature, time, order                                                                                                                   | Nothing without the private key                                                                                                                                                                                                                                               |
| A hole in the scripts                            | Little code, strict patterns, no dangerous functions, a review before opening                                                            | Submissions could be read or lost; other sites of the web space are at risk                                                                                                                                                                                                   |
| A break-in through another site of the web space | No secret in the folder, lists are signed, the backup of the entries is encrypted                                                        | What waits or is sent meanwhile could be read, changed or lost, so that an entry may appear that its player cannot remove, or a removal not arrive; group hashes could be read; lists could vanish until they are stored again                                                |
| A changed or an old list                         | Signature, path and time inside the signed content                                                                                       | A game that never saw a newer list cannot tell that one is old; it shows the date                                                                                                                                                                                             |
| Flood from one sender                            | 20 submissions and 60 other requests an hour for each address, or for each /64 with IPv6                                                 | Players behind the same address share the limit                                                                                                                                                                                                                               |
| Flood from many senders                          | Refusal before PHP starts where Apache can, 1,000 submissions a day, 500 waiting, 2,000 requests for removal                             | **Publishing can be blocked for a while**, and with many addresses a removal too; the lists stay readable                                                                                                                                                                     |
| An attack on the line of the host                | None of our own                                                                                                                          | Everything on the web space is away until the host reacts; the game shows the lists it read last                                                                                                                                                                              |
| A full disk                                      | 200 MB for everything that waits, then refusal; files appear as a whole or not at all                                                    | As with a flood                                                                                                                                                                                                                                                               |
| All files of the server deleted                  | The checker has all entries and stores the lists again                                                                                   | Runs that were waiting have to be sent again                                                                                                                                                                                                                                  |
| A release of the game taken over                 | Nothing downloaded runs with the key; a release runs only in the replay                                                                  | Wrong verdicts for runs of that version, signed until somebody notices, and what code in the replay can do (above). The courier still reads the list of files of the archive and strips it                                                                                    |
| The signing key stolen                           | Only the courier and the owner of the project can read it; the second key replaces it                                                    | Until an update of the game removes the first key, forged lists are possible for whoever also reaches the web space                                                                                                                                                           |
| The checker or its project lost                  | Old versions of the entries are kept for up to 14 days, an encrypted backup of each day lies on the web space, the second key is offline | Entries and removals since the last backup                                                                                                                                                                                                                                    |
| The Google account taken over                    | Second factor, a project of its own, an administrator account that is not used every day                                                 | The attacker could sign lists until the second key replaces the first, and read all entries                                                                                                                                                                                   |
| Costs driven up by a flood                       | Fixed starts, limits of time, no repetition, a spend cap                                                                                 | Some cents until the cap acts                                                                                                                                                                                                                                                 |
| The account of the host taken over               | Sign-in with a second factor                                                                                                             | The attacker could take the server away or read what is sent, but not sign                                                                                                                                                                                                    |

Nobody can promise that a server is never attacked successfully. The design makes sure that it is not worth it: there is
nothing to steal that opens another door, nothing to forge, and nothing that cannot be stored again.

## Terms of the providers

Read on 2026-12-24; read them again before the server opens.

- **Host** ([terms of netcup](https://www.netcup.com/de/agb)): services that cause a particularly high load are
  forbidden on shared web space, and customers make their own backups. The server only stores small files, does no work
  for reading, and refuses early; the entries and their copies are with the checker. Under an attack the host may block
  the web space for a time, the other sites on it included.
- **Google** ([free tier](https://docs.cloud.google.com/free/docs/free-cloud-features)): jobs like these are what Cloud
  Run is made for. A billing account with a means of payment is needed. Google can change the free tier with 30 days'
  notice.
- **GitHub**: tests the code, holds the source and offers the releases that the checker downloads. It gets no data of
  players. What the maintainer's checkout holds goes into the next image.

## What the maintainer does

Before the server opens:

- Create the project and the billing account at Google, run `setup-cloud.sh`, add the signing key to the secret, create
  the spend cap and start the checker once ([README](../score-server/README.md#set-it-up)). No agent does this, because
  it needs the sign-in and the means of payment of the maintainer.
- Turn on sign-in with a second factor for the host, Google and GitHub, switch off every access to the web space that is
  not used, and keep all software on it up to date.
- Check that the contracts with the host and with Google cover processing of personal data, name both on the [privacy
  page](https://micropolis.daniel-heid.de/privacy/) and bring it up to date
  ([#1600](https://github.com/dheid/micropolis/issues/1600)).
- [Install the server](../score-server/README.md#install-it) from the ZIP of `package.sh` and run the [check from
  outside](../score-server/README.md#check-it-from-outside) until it is green
  ([#1603](https://github.com/dheid/micropolis/issues/1603)). No DNS entry, mailbox or other site is touched, and there
  is no automatic upload (maintainer decision of 2026-12-25), because a login in GitHub would open the whole web space.
- Set up [the watcher](../score-server/README.md#the-watcher), which mails when the checker's
  [daily check](../score-server/README.md#the-daily-check-and-the-sign-of-life) finds something or no sign of life
  arrives, and try it.
- Open it only after the security review ([#1605](https://github.com/dheid/micropolis/issues/1605)).

From then on, honestly counted:

- look at the e-mail of the watcher, then at the log of the checker;
- upload a new version of the server after a change of its files, and check it from outside;
- answer players who lost their deletion key;
- rebuild the container of the checker with current base images every few months, and renew what the daily check reports
  as expiring;
- try once a year that the [backup of the entries](../score-server/README.md#the-backup-of-the-entries) can be decrypted,
  which the checker makes every day;
- replace the key if it may have been seen.

**A web space of its own** would end the shared system user and keep an attack away from the other sites. It is the best
single improvement, costs a second contract and can follow at any time: only the subdomain moves then, not the game.

## Switching off

- The file `state/closed` on the web space refuses submissions and requests for removal at once; the lists stay.
- [Pausing the timer](../score-server/README.md#pause) stops the checker; runs wait for up to 30 days.
- Switching off the subdomain ends everything online. The game shows the lists it read last, then its local list.
- To end it for good: switch off the subdomain, delete the folder, delete the project at Google and the copies of the
  entries, and remove the switch from the game with the next release.

## For players

Draft for the dialog ([#191](https://github.com/dheid/micropolis/issues/191)) and the privacy page
([#1600](https://github.com/dheid/micropolis/issues/1600)):

> Nothing is sent until you press **Publish**. Then everybody can see your result, the day, your version of the game,
> whether you play on a computer or on Android, some facts about your city and a made-up name, for example
> "Mayor Amber Harbor 4821". Your country is shown only if you choose one.
>
> The game also sends the moves of your run, so that we can play them again and check the result. That happens on a
> computer of Google in Belgium. The moves are not published and are deleted after the check, at the latest after 30
> days. The check usually takes up to a day.
>
> You can remove your result at any time in the game. It then leaves the lists, usually within a day, and our backups
> after 14 days.
>
> The check shows that a result is possible under the rules. It cannot show whether a person or a program played.

