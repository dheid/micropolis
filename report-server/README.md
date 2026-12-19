# Report server

Takes the problem reports that players send with **Help → Report a Problem** and mails them, with the picture and the
city attached, to the maintainer, so that nobody needs a GitHub account to report a problem
([#176](https://github.com/dheid/micropolis/issues/176)). It is a small PHP script for ordinary web space; the game sends
to `https://micropolis-report.daniel-heid.de/` (`HttpReportService`). Nothing it receives is published.

## Install it

The web space needs PHP 8.2 or newer and must be able to send mail with PHP's `mail()`.

1. Fetch the mail library with [Composer](https://getcomposer.org): `composer install --no-dev` in this folder.
2. Copy `config.example.php` to `config.php` and fill in the addresses. `from` has to be an address of the web space's own
   domain, or mail servers take the mail for spam.
3. Upload `composer.json`, `config.php`, `public/`, `src/` and `vendor/` to a folder of the web space.
4. Point the subdomain `micropolis-report` at the folder **`public/`**, so that the configuration cannot be reached from
   outside, with a TLS certificate. PHP's `post_max_size` must be at least `8M`.
5. Try it: this answers `204` and the mail arrives.

   ```bash
   curl -i -H 'X-Micropolis-Report: 1' -d 'title=Test' -d 'text=Does it arrive?' https://micropolis-report.daniel-heid.de/
   ```

An update of the library by Dependabot reaches the web space only when you repeat steps 1 and 3.

## The request

A `POST` with the header `X-Micropolis-Report: 1` (so that no web page can send one through the browser of a visitor) and
the fields of an ordinary form:

|   Field   |                                 Content                                 |
|-----------|-------------------------------------------------------------------------|
| `text`    | The report, at most 200,000 bytes; required                             |
| `title`   | The subject of the mail                                                 |
| `reply`   | The e-mail address of the player for questions                          |
| `picture` | A PNG, at most 3.5 MB, as Base64 with the URL alphabet, without padding |
| `city`    | A city file, at most 1 MB, encoded in the same way                      |

The answer has no content: `204` means mailed, `400` a wrong field, `413` too large, `429` too many reports (the limits
are in `config.php`) and `502` that the mail could not be sent. The limits count senders by a keyed hash of their address,
which the first report after an hour removes.

Game versions in use keep sending to this address and in this form, so change neither without a replacement that
understands both.

## Test it

```bash
composer install && ./test.sh
```

The test starts the script in PHP's own web server with a fake `sendmail`, so it sends no mail.
