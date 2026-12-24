# Online highscores: privacy and security

How results get from the game into a public list, which data that takes, and what protects it
([#188](https://github.com/dheid/micropolis/issues/188)). **Nothing of this exists yet.** The issues of the milestone
[Highscores](https://github.com/dheid/micropolis/milestone/19) build it after the maintainer approved this document, and
a change that contradicts it changes this document first. The local highscores need none of it and work offline.

## Goals

1. Nobody can break in and gain something, and nobody can easily put the lists out of action. If it happens all the same,
   the damage is small and repaired quickly.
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
- It accepts requests of the checker only with a signature over method, script, time and content. The time may differ by
  at most 300 seconds and must be later than that of the last request, so a recorded request is worthless.
- Every field must match a full pattern before anything else happens. File names are made only from checked ids, files of
  the checker always end in `.json` and stay below `lists/`, and no script is ever executed there.
- Code that turns data into commands does not occur: no `eval`, `unserialize`, `exec`, `include` with a variable, upload
  field or request to another server. A test looks for them.
- `open_basedir` is narrowed to the folder of the server first. Other sites may share the web space and its system user,
  so this is one more wall and not the only one; that is why nothing worth stealing lies there.

### The checker: outside of the web space, without an open port

The checker runs on a computer of the maintainer, by a timer while the computer is on, or by hand. It only opens
connections itself, so nobody can reach it from outside.

- The replay runs in a container without network, without the key, with a read-only file system and limits for memory and
  time. A run consists of data only; no code of a player is ever executed.
- The private key and the file of all entries stay on this computer. The web space gets only finished lists.
- A run is usually checked within a day. The dialog says so, and nobody has to wait for it to go on playing.

**Why not GitHub Actions?** The first plan was a workflow every hour. The
[terms of GitHub](https://docs.github.com/en/site-policy/github-terms/github-terms-for-additional-products-and-features#actions)
allow Actions only "to develop and test your application(s)" and name use "as part of a serverless application" as not
allowed; a violation may cost the account, and with it the project. Besides, logs and artifacts of a public repository
can be read by others, and GitHub would process data of players. The checker is one script, so it can move to a small server later
if the maintainer's computer is off too often; nothing changes for the game or the web space.

### Keys

- ECDSA P-256 with SHA-256, because the JDK, Android, PHP and OpenSSL all have it, so no library is needed.
- Requests and lists are signed with different first lines, so a signature for one is never valid for the other.
- The signed content names its own path and its time. The game refuses a list in the wrong place and one that is older
  than the list it already has.
- The game and the server know **two** public keys. The private key of the second is kept offline, apart from the checker. If
  the first is stolen or lost, the second takes over without locking out older versions of the game.

## What the replay proves

It proves that these moves reach this result with this version of the game. It does **not** prove who played, or that no
program chose the moves. That cannot be excluded without spying on players, so the rules and the page about privacy say
it openly. Results with aids and results of different modes or levels have boards of their own or stay local.

## Data

All data belongs to a random id, not to an account. The game asks for no name, email address or age, and there is no free
text that somebody would have to moderate. A stable public name can still tell results of one player apart from others,
so all of it is treated as personal data.

|           Data           |                         What for                         |             Who sees it              |               Deleted                |
|--------------------------|----------------------------------------------------------|--------------------------------------|--------------------------------------|
| `id`, random             | Finds the entry again                                    | Everybody                            | With the entry                       |
| `name`, three numbers    | The public name from words of the game, chosen by lot    | Everybody                            | With the entry                       |
| `board` and `value`      | The result; the value in the list comes from the replay  | Everybody                            | With the entry                       |
| Day of the submission    | Lists of a week or quarter                               | Everybody                            | With the entry                       |
| `game`, version          | The replay needs the same version                        | Everybody                            | With the entry                       |
| `platform`               | List for desktop or Android                              | Everybody                            | With the entry                       |
| `country`, optional      | List of a country; empty until the player chooses one    | Everybody                            | With the entry                       |
| Facts of the run (#1579) | Shows how the result was reached; computed by the replay | Everybody                            | With the entry                       |
| `group`, optional        | SHA-256 of the code of a group of friends                | Whoever knows the code; the operator | With the entry                       |
| `key`                    | SHA-256 of the deletion key, proves who may delete       | The operator                         | With the entry                       |
| `moves`                  | The moves of the run for the replay                      | The operator                         | After the verdict, at most 30 days   |
| `protocol`               | Form of the request                                      | Nobody, it is not kept               | At once                              |
| State of the check       | "In the list" or "refused" with the reason               | Whoever knows the id                 | After 30 days                        |
| `secret`, when deleting  | The deletion key itself                                  | The operator                         | After the deletion                   |
| Address of the sender    | Limit against floods, only as a hash with a random key   | Nobody                               | After an hour, with the next request |

The web server of the host may log requests with their address, as it does for every web page; the scripts log none. The
moves contain no names, no paths and no time of day. City names stay on the player's computer.

**Deleting**: the game keeps the deletion key and offers **Remove from the internet** for each published result. A run
that still waits is deleted at once. An entry leaves the lists with the next run of the checker, usually within a day,
and the backups after 14 days. Whoever lost the key writes to the operator and names the id.

**Asking first**: reading the lists is a setting that is off at first. Publishing is a decision for each result. Nothing
is sent in the background, and no message asks for it.

**Groups to compare with** are everybody, a country, the platform and friends with a common code. There are no age groups,
because they would need the age of players, children included.

## Threats and answers

|                      Threat                      |                                                    Answer                                                     |                                                       What remains                                                        |
|--------------------------------------------------|---------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------|
| A changed value                                  | The value comes from the replay                                                                               | Nothing known                                                                                                             |
| A program that plays                             | None; the rules say it                                                                                        | Such results can be in the lists                                                                                          |
| A hostile run (huge, endless, damaged)           | Limits before memory is allocated, strict reading, fuzz tests, two minutes per run, container without network | A hole in the JVM **and** the container at once                                                                           |
| Forged or repeated requests of the checker       | Signature, time, order                                                                                        | Nothing without the private key                                                                                           |
| A hole in the scripts                            | Little code, strict patterns, no dangerous functions, a review before opening                                 | Submissions could be read or lost; other sites of the web space are at risk                                               |
| A break-in through another site of the web space | No secret in the folder, lists are signed                                                                     | Waiting runs, deletion keys sent meanwhile and group hashes could be read; lists could vanish until they are stored again |
| A changed or an old list                         | Signature, path and time inside the signed content                                                            | A game that never saw a newer list cannot tell that one is old; it shows the date                                         |
| Flood from one sender                            | 20 submissions an hour for each address, or for each /64 with IPv6                                            | Players behind the same address share the limit                                                                           |
| Flood from many senders                          | Refusal before PHP starts, 1,000 submissions a day, 500 waiting                                               | **Publishing can be blocked for a while**; the lists stay readable                                                        |
| An attack on the line of the host                | None of our own                                                                                               | Everything on the web space is away until the host reacts; the game shows the lists it read last                          |
| A full disk                                      | 200 MB for everything that waits, then refusal                                                                | As with a flood                                                                                                           |
| All files of the server deleted                  | The checker has all entries and stores the lists again                                                        | Runs that were waiting have to be sent again                                                                              |
| The signing key stolen                           | The key is only on the checker; the second key replaces it                                                    | Until an update of the game removes the first key, forged lists are possible for whoever also reaches the web space       |
| The checker lost                                 | Copies of the entries for 14 days on another disk, second key offline                                         | Entries since the last copy                                                                                               |
| The account of the host taken over               | Sign-in with a second factor                                                                                  | The attacker could take the server away or read what is sent, but not sign                                                |

Nobody can promise that a server is never attacked successfully. The design makes sure that it is not worth it: there is
nothing to steal that opens another door, nothing to forge, and nothing that cannot be stored again.

## Terms of the providers

Read on 2026-12-24; read them again before the server opens.

- **Host** ([terms of netcup](https://www.netcup.com/de/agb)): services that cause a particularly high load are forbidden
  on shared web space, and customers make their own backups. The server only stores small files, does no work for reading,
  and refuses early; the copies are on the checker. Under an attack the host may block the web space for a time, the other
  sites on it included.
- **GitHub**: is not part of the way of a score. The repository only tests the code.

## What the maintainer does

Before the server opens:

- Turn on sign-in with a second factor for the host and GitHub, switch off every access to the web space that is not used,
  and keep all software on it up to date.
- Check that the contract with the host covers processing of personal data, and bring the
  [privacy page](https://micropolis.daniel-heid.de/privacy/) up to date ([#1600](https://github.com/dheid/micropolis/issues/1600)).
- Install the server and run the check from outside ([#1603](https://github.com/dheid/micropolis/issues/1603)). No DNS entry,
  mailbox or other site is touched, and there is no automatic upload, because a login in GitHub would open the whole web
  space.
- Open it only after the security review ([#1605](https://github.com/dheid/micropolis/issues/1605)).

From then on, honestly counted:

- let the checker run and look at its message when it fails;
- answer players who lost their deletion key;
- update the container of the checker, and renew what the daily check reports as expiring;
- replace the key if it may have been seen.

**A web space of its own** would end the shared system user and keep an attack away from the other sites. It is the best
single improvement, costs a second contract and can follow at any time: only the subdomain moves then, not the game.

## Switching off

- `state/closed` on the web space refuses submissions at once; the lists stay.
- Switching off the subdomain ends everything online. The game shows the lists it read last, then its local list.
- To end it for good: switch off the subdomain, delete the folder, delete the entries and their copies on the checker, and
  remove the switch from the game with the next release.

## For players

Draft for the dialog ([#191](https://github.com/dheid/micropolis/issues/191)) and the privacy page
([#1600](https://github.com/dheid/micropolis/issues/1600)):

> Nothing is sent until you press **Publish**. Then everybody can see your result, the day, your version of the game,
> whether you play on a computer or on Android, some facts about your city and a made-up name such as "Mayor Amber Harbor
>
>> 4821". Your country is shown only if you choose one.
>
> The game also sends the moves of your run, so that we can play them again and check the result. They are not published
> and are deleted after the check, at the latest after 30 days. The check usually takes up to a day.
>
> You can remove your result at any time in the game. It then leaves the lists, usually within a day, and our backups
> after 14 days.
>
> The check shows that a result is possible under the rules. It cannot show whether a person or a program played.

