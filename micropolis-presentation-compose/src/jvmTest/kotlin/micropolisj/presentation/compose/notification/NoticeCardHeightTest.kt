// This file is part of MicropolisJ.
// Copyright (C) 2013 Jason Long
// Portions Copyright (C) 1989-2007 Electronic Arts Inc.
//
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.
package micropolisj.presentation.compose.notification

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.event.MicropolisMessage
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.notification.PlaceShower
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.minimap.FakeViewport
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class NoticeCardHeightTest {
  private val city = City(Random(1))
  private val board = NotificationBoard(city.mapSource, { false }) { GameMode.MODERN }
  private val shower = PlaceShower(MiniMapModel(city.mapSource, FakeViewport()))

  @Test
  fun showsTheCauseOfADisasterWithoutScrolling() = runComposeUiTest {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        NoticeCard(board, shower, { InterfaceTheme.LIGHT }, GraphicsSet.classic())
      }
    }
    board.cityMessage(MicropolisMessage.MONSTER_REPORT, CityLocation(30, 24), 0)
    waitForIdle()

    assertThat(onNodeWithTag("cause").getUnclippedBoundsInRoot().bottom)
      .isLessThanOrEqualTo(onNodeWithText("Show on Map").getUnclippedBoundsInRoot().top)
  }
}
