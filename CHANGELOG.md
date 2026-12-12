# Changelog

## [2.2.0](https://github.com/dheid/micropolis/compare/v2.1.1...v2.2.0) (2026-12-12)


### Features

* add persistent user settings ([#121](https://github.com/dheid/micropolis/issues/121)) ([d6ba8a8](https://github.com/dheid/micropolis/commit/d6ba8a87b33ae5ce9aad0e8c7216a4cc2314fda4))


### Bug Fixes

* add CityRect.hashCode and avoid negated comparators ([#122](https://github.com/dheid/micropolis/issues/122)) ([306bbbb](https://github.com/dheid/micropolis/commit/306bbbb1e241e1f24c4193d02086055cd0801174))
* draw all layers of layered tiles ([#138](https://github.com/dheid/micropolis/issues/138)) ([89ce6b9](https://github.com/dheid/micropolis/commit/89ce6b933be29a7f5fe5c19687e784e90d99b689))
* harden the city loader and fuzz it with Jazzer ([#135](https://github.com/dheid/micropolis/issues/135)) ([3e0a39a](https://github.com/dheid/micropolis/commit/3e0a39a5791897f71d7c2962997c5b23fcf99ba6))
* start with full size window ([#116](https://github.com/dheid/micropolis/issues/116)) ([b4338be](https://github.com/dheid/micropolis/commit/b4338befa5420a6e157f3cf52256a7bf0102eb00))
* use bilinear interpolation while drawing ([#120](https://github.com/dheid/micropolis/issues/120)) ([f9d171d](https://github.com/dheid/micropolis/commit/f9d171dcddbb761647c9a6c660c6b4d15b17f4e9))

## [2.1.1](https://github.com/dheid/micropolis/compare/v2.1.0...v2.1.1) (2026-12-11)


### Bug Fixes

* make release-please update the version in pom.xml ([#99](https://github.com/dheid/micropolis/issues/99)) ([c3310f5](https://github.com/dheid/micropolis/commit/c3310f5c2d004b3ae3f9cefb1a46193e5c33c690))

## [2.1.0](https://github.com/dheid/micropolis/compare/v2.0.0...v2.1.0) (2026-12-11)

### Features

* build native installers with a bundled Java runtime ([#76](https://github.com/dheid/micropolis/issues/76)) ([fabaf3b](https://github.com/dheid/micropolis/commit/fabaf3bed63df24e88383384b2002d5f74d22026))
* make the simulation deterministic with an injectable RandomGenerator ([#75](https://github.com/dheid/micropolis/issues/75)) ([08cbb58](https://github.com/dheid/micropolis/commit/08cbb5899aff4360bf7a1a836718c178980693c3)), closes [#47](https://github.com/dheid/micropolis/issues/47)
