# Report server

Takes the problem reports that players send with **Help → Report a Problem** and files each as an issue of a **private**
GitHub repository, with the picture and the city as files beside it, so that nobody needs a GitHub account to report a
problem ([#176](https://github.com/dheid/micropolis/issues/176)). It is a small PHP script without libraries for ordinary
web space; the game sends to `https://micropolis-report.daniel-heid.de/` (`HttpReportService`). Nothing it receives is
published: it files nothing if the repository is not private, because a report may hold an email address.

## Install it

The web space needs PHP 8.2 or newer with OpenSSL and `allow_url_fopen`.

1. Create a private repository for the reports, with a README so that it has a branch. GitHub sends no mail about the
   issues that your own token files, unless you turn on "Include your own updates" in your notification settings or let a
   workflow of the repository comment them.
2. Create a [fine-grained token](https://github.com/settings/personal-access-tokens/new) for this repository alone, with
   the permissions **Contents** and **Issues**, both read and write, and nothing else. Note when it expires: after that
   no report arrives, and players are told that sending failed.
3. Copy `config.example.php` to `config.php` and fill in the repository and the token.
4. Upload `config.php`, `public/` and `src/` to a folder of the web space.
5. Point the subdomain `micropolis-report` at the folder **`public/`**, so that the token cannot be reached from outside,
   with a TLS certificate. PHP's `post_max_size` must be at least `8M`, and its `open_basedir`, if set, must include the
   folder above `public/` (in Plesk, choose the value with `{WEBSPACEROOT}`); the script then locks itself into its folder.
6. Try it: this answers `204` and the issue appears.

   ```bash
   curl -i -H 'X-Micropolis-Report: 1' -d 'title=Test' -d 'text=Does it arrive?' https://micropolis-report.daniel-heid.de/
   ```

GitHub cannot transfer an issue from a private repository to a public one, so open a new issue in the project for a problem
worth fixing, without the address of the player. To delete a report, delete its issue and its folder below `reports/`; the
files stay in the Git history until you rewrite it.

## The request

A `POST` with the header `X-Micropolis-Report: 1` (so that no web page can send one through the browser of a visitor) and
the fields of an ordinary form:

|   Field   |                                 Content                                 |
|-----------|-------------------------------------------------------------------------|
| `text`    | The report, at most 200,000 bytes; required                             |
| `title`   | The title of the issue                                                  |
| `reply`   | The e-mail address of the player for questions                          |
| `picture` | A PNG, at most 3.5 MB, as Base64 with the URL alphabet, without padding |
| `city`    | A city file, at most 1 MB, encoded in the same way                      |

The answer has no content: `204` means filed, `400` a wrong field, `413` too large, `429` too many reports (the limits
are in `config.php`) and `502` that GitHub did not take the report (the reason is in the error log of PHP). The limits count senders by a keyed hash of their address,
which the first report after an hour removes.

A request with the field `check` instead of a report files nothing: `204` means that the script can read its configuration
and write its state, that GitHub accepts the token and that no report was lost in the last 24 hours. Call it regularly to
hear of a failure, at most as often as `perSender` allows:

```bash
curl -i -H 'X-Micropolis-Report: 1' -d check=1 https://micropolis-report.daniel-heid.de/
```

Game versions in use keep sending to this address and in this form, so change neither without a replacement that
understands both.

## Test it

```bash
./test.sh
```

The test starts the script in PHP's own web server beside a stand-in for the GitHub API
(`test-github.php`), so it files nothing.
