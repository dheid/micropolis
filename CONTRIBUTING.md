# Contributing

Micropolis needs volunteer developers to make this game more satisfying for everyone. You can contribute by opening issues, test the game or even develop on the source code.

## Issue Tracking

The [GitHub Issue Tracking](https://github.com/dheid/micropolis/issues) and [GitHub Projects (https://github.com/dheid/micropolis/projects) shall be a good management space to interact with others and discuss bugs, features and improvements.

## Testing

This project started without any tests, but this should end now. Please ensure that you write at least a unit test even before you change or add anything. If necessary, please change the existing code to make it testable.

## Submitting changes

Please send a [Pull Request](https://github.com/dheid/micropolis/pulls) with a clear list of what you've done. When you send a pull request, don't forget to add at least a unit test for your change. We can always use more test coverage. Please follow the [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html).

Always write a clear log message for your commits with a short brief summary of the commit.

## Commit messages and releases

Releases are automated with [release-please](https://github.com/googleapis/release-please). Please use [Conventional Commits](https://www.conventionalcommits.org) for commit messages and pull request titles (pull requests are squash-merged, so the title becomes the commit message):

- `fix: ...` creates a patch release (2.0.0 -> 2.0.1)
- `feat: ...` creates a minor release (2.0.0 -> 2.1.0)
- `feat!: ...` or a `BREAKING CHANGE:` footer creates a major release
- `docs:`, `test:`, `build:`, `ci:`, `chore:`, `refactor:`, `perf:` do not trigger a release on their own

On every push to `main` a release pull request is kept up to date with the new version and the changelog. Merging it tags the release, publishes it on GitHub and attaches the built JAR.

Thank your very much!

Daniel
