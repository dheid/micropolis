// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.window;

import static micropolisj.presentation.client.newcity.RecentCityOffer.recentCities;
import static micropolisj.presentation.compose.newcity.NewCityDialogKt.showNewCityDialog;

import java.net.URI;
import java.security.SecureRandom;
import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import kotlin.Unit;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.game.NewCityChoice;
import micropolisj.presentation.client.game.OfferedLesson;
import micropolisj.presentation.client.newcity.DiskCityFileTimes;
import micropolisj.presentation.client.newcity.GeneratedMaps;
import micropolisj.presentation.client.newcity.NewCityActions;
import micropolisj.presentation.client.newcity.NewCityChooser;
import micropolisj.presentation.client.persistence.CityFiles;
import micropolisj.presentation.client.score.accepting.FixedMapOffers;
import micropolisj.presentation.client.setting.SettingsActions;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.tutorial.TutorialCities;
import micropolisj.presentation.client.tutorial.lesson.LessonCatalog;
import micropolisj.presentation.compose.dialog.DialogHost;
import micropolisj.presentation.compose.newcity.NewCityParts;
import micropolisj.presentation.compose.title.TitleScreen;
import micropolisj.subsystem.platform.DesktopBrowser;

/**
 * Shows the "new city" dialog, start a new city or load a saved one, as composables in a dialog of
 * the game; an untested adapter like the other dialog hosts (AGENTS.md 5.4a).
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class NewCityDialog {
  private final DialogHost host;
  private final UserSettings settings;
  private final Supplier<City> cities;
  private final CityFiles files;
  private final SettingsActions preferences;
  private final Supplier<CompletionStage<?>> settingsDialog;
  private final float zoom;
  private final TitleScreen title;
  private final BooleanSupplier batterySaving;
  private final TutorialCities tutorials;
  private final Runnable mapMade;
  private final FixedMapOffers fixedMaps;

  /**
   * Shows the dialog, with a cancel button if {@code showCancelOption}; completes once it is
   * closed.
   */
  CompletionStage<Unit> show(boolean showCancelOption) {
    if (showCancelOption) {
      return open(/* showCancelOption= */ true, () -> "");
    }
    // the first start: a living city shows behind the dialog and goes when the dialog closes
    title.show(
        settings.getOptions().effectsOn(),
        settings.getOptions().reducedMotion(),
        batterySaving.getAsBoolean());
    return open(/* showCancelOption= */ false, () -> "")
        .whenComplete((closed, error) -> title.hide());
  }

  /**
   * Asks what to play after a game that ended, under the {@code note} about it unless that is
   * empty.
   */
  CompletionStage<Unit> showAfterGame(Supplier<String> note) {
    return open(/* showCancelOption= */ true, note);
  }

  private CompletionStage<Unit> open(boolean showCancelOption, Supplier<String> note) {
    return showNewCityDialog(
        host, preferences.currentTheme(), zoom, note, close -> parts(close, showCancelOption));
  }

  private NewCityParts parts(Runnable close, boolean showCancelOption) {
    OfferedLesson suggested = tutorials.offer(LessonCatalog.ALL.getFirst());
    NewCityChoice choice =
        new NewCityChoice(
            settings,
            files,
            new ComposeUserPrompts(
                host,
                new ComposePromptDialog(host, GuiStrings.STRINGS, preferences::currentTheme, zoom),
                preferences::currentTheme,
                zoom),
            () -> ScenarioDialog.choose(host, preferences::currentTheme, zoom),
            suggested,
            close,
            !showCancelOption);
    NewCityChooser chooser =
        new NewCityChooser(
            new GeneratedMaps(
                cities,
                () -> settings.getOptions().newCityMode(),
                choice::play,
                new SecureRandom()::nextLong),
            settings.getOptions().difficulty(),
            showCancelOption,
            close);
    chooser.announceMaps(mapMade);
    return new NewCityParts(
        chooser,
        showCancelOption,
        new NewCityActions(
            choice::load, choice::loadSample, choice::startScenario, settingsDialog, close),
        NewCityLessons.listed(
            tutorials, settings.getLessons(), lesson -> lesson.mapIn(cities), choice),
        showCancelOption
            ? List.of()
            : recentCities(settings.getRecentCities(), new DiskCityFileTimes()),
        choice::continueCity,
        address -> new DesktopBrowser().open(URI.create(address)),
        fixedMaps.weekly(cities, choice::playFixed, new SecureRandom()::nextLong),
        fixedMaps.challenge(cities, choice::playFixed, new SecureRandom()::nextLong),
        () -> settings.getOptions().difficulty());
  }
}
