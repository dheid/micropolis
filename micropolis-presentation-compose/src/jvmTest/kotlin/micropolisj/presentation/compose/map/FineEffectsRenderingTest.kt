package micropolisj.presentation.compose.map

import java.awt.image.BufferedImage
import kotlin.math.abs
import micropolisj.foundation.map.TileConstants.FIRE
import micropolisj.foundation.map.TileConstants.FLOOD
import micropolisj.foundation.map.TileConstants.HOUSE
import micropolisj.foundation.map.TileConstants.NUCLEAR
import micropolisj.foundation.map.TileConstants.RADTILE
import micropolisj.foundation.map.TileConstants.RIVER
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileConstants.WOODS
import micropolisj.presentation.client.maplook.light.DayPhase
import micropolisj.presentation.client.maplook.light.LightMix
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.effect.smogPicture
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val TILES = 8
private const val VIEW = TILES * FINE_TILE
private const val SHORE = 5
private val CHANNEL_SHIFTS = listOf(0, 8, 16)

/** The part of an effect that moves pixels that may lie elsewhere, as a fine map rounds less. */
private const val STRAY = 0.05

/** The same for a border, which runs between two classic pixels; at a wrong scale it is above 1. */
private const val STRAY_BORDER = 0.5

/**
 * The effects count in units of a tile and not in the pixels of its picture, so they draw at the
 * same places with a set of 32 pixels as with the classic one. The fine set of this test has no
 * picture of its own: the classic ones stand in, two by two pixels each, so that only the effect
 * can differ.
 */
class FineEffectsRenderingTest {
  private val city = builtCity()
  private val classic: MapLayer
  private val fine: MapLayer

  init {
    val rows =
      listOf(
        listOf(RIVER, RIVER, RIVER, RIVER, RIVER, RIVER, RIVER, RIVER),
        listOf(RIVER, FLOOD, FLOOD, RIVER, RIVER, SHORE.toChar(), RIVER, RIVER),
        listOf(SHORE.toChar(), FLOOD, FLOOD, WOODS, WOODS, WOODS, RIVER, RIVER),
        listOf(WOODS, WOODS, WOODS, WOODS, WOODS, WOODS, ROADS, ROADS),
        listOf(ROADS, ROADS, ROADS, ROADS, HOUSE, HOUSE, WOODS, WOODS),
        listOf(HOUSE, NUCLEAR, HOUSE, HOUSE, FIRE, HOUSE, WOODS, SHORE.toChar()),
        listOf(HOUSE, HOUSE, RADTILE, HOUSE, HOUSE, HOUSE, RIVER, RIVER),
        listOf(WOODS, FIRE, WOODS, ROADS, ROADS, ROADS, RIVER, RIVER),
      )
    rows.forEachIndexed { y, row ->
      row.forEachIndexed { x, tile -> city.cityMap.setTile(x, y, tile) }
    }
    classic = moving(TileSheets())
    fine = moving(TileSheets(emptyFineSet))
  }

  // after three next images, so that the waves are not at their start
  private fun moving(sheets: TileSheets): MapLayer =
    layerOf(city, reducedMotion = false, sheets = sheets).also { layer ->
      repeat(3) { layer.tilesAnimated() }
    }

  private fun drawn(scene: MapScene): BufferedImage = rendered(scene, VIEW, VIEW)

  // of the means of the squares of [block] pixels at the first of the two by two pixels that show
  // one classic pixel
  private fun difference(first: BufferedImage, second: BufferedImage, block: Int): Double =
    (0 until VIEW step 2).sumOf { y ->
      (0 until VIEW step 2).sumOf { x ->
        CHANNEL_SHIFTS.sumOf { shift ->
          abs(first.mean(x, y, block, shift) - second.mean(x, y, block, shift))
        }
      }
    }

  private fun BufferedImage.mean(x: Int, y: Int, block: Int, shift: Int): Double =
    square(x, y, block).map { it shr shift and 0xFF }.average()

  /**
   * The part of the [effect] on the classic map that the fine map shows elsewhere: compared at one
   * of the pixels of a classic one, or by the mean of [block] by [block] of them for an effect that
   * moves pixels, because a fine map moves them by half a classic pixel too.
   */
  private fun strayPart(block: Int = 1, effect: (MapLayer) -> MapScene): Double {
    val shown = drawn(effect(classic))
    val whole = difference(shown, drawn(plain(classic)), block)
    check(whole > 0) { "The effect does not show" }
    return difference(shown, drawn(effect(fine)), block) / whole
  }

  private fun plain(layer: MapLayer): MapScene =
    sceneOf(layer, tileSize = FINE_TILE, sprites = emptyArray(), tilesByShader = true)

  @Test
  fun `the shader draws the fine tiles as the classic ones`() {
    assertThat(drawn(plain(fine)).square(0, 0, VIEW))
      .isEqualTo(drawn(plain(classic)).square(0, 0, VIEW))
  }

  @Test
  fun `water and flood move at the same places`() {
    assertThat(
        strayPart {
          sceneOf(
            it,
            tileSize = FINE_TILE,
            sprites = emptyArray(),
            tilesByShader = true,
            waterShimmer = true,
            floodAnimation = true,
          )
        }
      )
      .isLessThan(0.01)
  }

  @Test
  fun `the surf lies at the same places`() {
    assertThat(
        strayPart {
          sceneOf(
            it,
            tileSize = FINE_TILE,
            sprites = emptyArray(),
            tilesByShader = true,
            surf = true,
          )
        }
      )
      .isLessThan(0.01)
  }

  @Test
  fun `woods sway as far`() {
    assertThat(
        strayPart(block = 2) {
          sceneOf(
            it,
            tileSize = FINE_TILE,
            sprites = emptyArray(),
            tilesByShader = true,
            swayingTrees = true,
          )
        }
      )
      .isLessThan(STRAY)
  }

  @Test
  fun `soft borders bend at the same places`() {
    assertThat(
        strayPart(block = 2) {
          sceneOf(
            it,
            tileSize = FINE_TILE,
            sprites = emptyArray(),
            tilesByShader = true,
            softBorders = true,
          )
        }
      )
      .isLessThan(STRAY_BORDER)
  }

  @Test
  fun `loops blend at the same places`() {
    assertThat(
        strayPart {
          sceneOf(
            it,
            tileSize = FINE_TILE,
            sprites = emptyArray(),
            tilesByShader = true,
            blendedAnimations = true,
            blendShare = 0.5f,
          )
        }
      )
      .isLessThan(0.01)
  }

  @Test
  fun `the contact shade lies at the same places`() {
    assertThat(
        strayPart(block = 2) {
          sceneOf(
            it,
            tileSize = FINE_TILE,
            sprites = emptyArray(),
            tilesByShader = true,
            contactShadows = true,
            buildingShadows = true,
            shadowLevel = 1f,
          )
        }
      )
      .isLessThan(STRAY)
  }

  @Test
  fun `the light of the day falls on the fine tiles too`() {
    assertThat(
        strayPart {
          sceneOf(
            it,
            tileSize = FINE_TILE,
            sprites = emptyArray(),
            tilesByShader = true,
            light = LightMix(DayPhase.DUSK, DayPhase.NIGHT, 500),
          )
        }
      )
      .isLessThan(0.01)
  }

  @Test
  fun `the effects that read no picture of a tile lie at the same places`() {
    assertThat(
        strayPart {
          sceneOf(
            it,
            tileSize = FINE_TILE,
            sprites = emptyArray(),
            tilesByShader = true,
            groundVariation = true,
            waterDepth = true,
            glitterLevel = 1f,
            buildingShadows = true,
            shadowLevel = 1f,
            cloudShadows = true,
            smog = smogPicture(pollutionLeftOf(3)),
            smogByShader = true,
            fireLight = true,
            radiation = true,
            nightLights = true,
            lightLevel = 1f,
            waterMirror = true,
          )
        }
      )
      .isLessThan(0.01)
  }
}
