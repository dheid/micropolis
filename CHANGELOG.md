# Changelog

## [2.3.0](https://github.com/dheid/micropolis/compare/v2.2.0...v2.3.0) (2026-12-12)


### Features

* add option to switch off screen shake and blinking ([#152](https://github.com/dheid/micropolis/issues/152)) ([7b28ba9](https://github.com/dheid/micropolis/commit/7b28ba9ae4a5f919ccded155f00d2b2a63da66df))
* autosave the city and save atomically ([#254](https://github.com/dheid/micropolis/issues/254)) ([30f5882](https://github.com/dheid/micropolis/commit/30f588286b08614fe4ce11a9db49601c34435b32))
* confirm disasters and bulldozing of large buildings ([#258](https://github.com/dheid/micropolis/issues/258)) ([24e8b9b](https://github.com/dheid/micropolis/commit/24e8b9bc42aae6e2723039c64caf875d7e233b60))
* modernize the About dialog ([#249](https://github.com/dheid/micropolis/issues/249)) ([1a78418](https://github.com/dheid/micropolis/commit/1a784180204b0d20286a024ffdf73ad8ee70555e))
* redesign the application icon as a pixel-art skyline ([#248](https://github.com/dheid/micropolis/issues/248)) ([54fff66](https://github.com/dheid/micropolis/commit/54fff6646094ed085fac9423a922f52ba995fdd6))


### Bug Fixes

* ask before overwriting an existing city file ([#201](https://github.com/dheid/micropolis/issues/201)) ([b8a5a6f](https://github.com/dheid/micropolis/commit/b8a5a6fb922ee4e2a556afebf3a011ae239b13f3))
* complete the de, fr and sv resource bundles ([#219](https://github.com/dheid/micropolis/issues/219)) ([b777469](https://github.com/dheid/micropolis/commit/b7774694459ab0f5f46a51f7f3ff4ab6c36194d8))
* reject foreign city files with a clear message ([#213](https://github.com/dheid/micropolis/issues/213)) ([b1602e6](https://github.com/dheid/micropolis/commit/b1602e634ef752b9f310b9fc59a5882533c4d63c))
* release the replaced city after loading or starting one ([#220](https://github.com/dheid/micropolis/issues/220)) ([6cc57df](https://github.com/dheid/micropolis/commit/6cc57df7583fd48d56323e0075d1ad119225494e))
* scale the user interface on high-resolution screens ([#243](https://github.com/dheid/micropolis/issues/243)) ([0bd2611](https://github.com/dheid/micropolis/commit/0bd26112a7bfa86b7b328e6b754147d92797dd8c))
* show the power state in the mini map and compare renderings in tests ([#225](https://github.com/dheid/micropolis/issues/225)) ([cd71f93](https://github.com/dheid/micropolis/commit/cd71f937b2d72ae54eee7566a49058c904a6bd7b))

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
