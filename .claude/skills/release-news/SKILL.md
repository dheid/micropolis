# Release news

Prepare a release of dheid/micropolis up to the point where the maintainer merges the release pull request: write the
news for players and open the pull request for them. Use when the user wants to prepare a release or the status `release-news` of the release pull
request is pending; the process is in [CONTRIBUTING.md](../../../CONTRIBUTING.md) section 6.

## 1. Read the release

```bash
gh pr list -R dheid/micropolis --search 'chore(main): release in:title' --state open --json number,title,headRefName
gh pr diff <number> -R dheid/micropolis -- CHANGELOG.md | rg '^\+'      # what the release contains
head -20 website/src/news.json                                           # format and tone of the earlier entries
```

## 2. Write the entry

- Add the entry for the version at the top of `website/src/news.json`, in a branch of its own (release-please overwrites
  the release pull request).
- A `title` and at most three points; each starts with the benefit for players, without technical terms. Take them from
  the `feat:` entries that players see; `"points": []` when nothing changes for them.
- `cd website && node --test tests/news.test.mjs` must pass.

## 3. Open the pull request

Commit as `docs: add the news for players of <version>`, then follow the [open-pr](../open-pr/SKILL.md) skill. When it
is merged, the status `release-news` of the release pull request turns green by itself; tell the maintainer that merging it
is the release; reread the entry first if more features landed meanwhile.
