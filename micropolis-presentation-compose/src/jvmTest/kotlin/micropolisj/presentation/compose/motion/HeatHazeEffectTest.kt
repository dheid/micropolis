package micropolisj.presentation.compose.motion

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import micropolisj.presentation.client.maplook.effect.HeatHaze
import micropolisj.presentation.compose.effect.PICTURE_HEIGHT
import micropolisj.presentation.compose.effect.PICTURE_WIDTH
import micropolisj.presentation.compose.effect.pictureWith
import micropolisj.presentation.compose.effect.row
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import org.junit.jupiter.api.Test

/** A tile of the test picture, in pixels; the picture is 5 by 5 tiles. */
private const val TILE = 20f
private const val TILES = 5

/** The fire stands in the third column and the fourth row of tiles. */
private const val FIRE_X = 2
private const val FIRE_Y = 3

/** The black and the white half of the picture meet in the middle of the fire's column. */
private const val BORDER = PICTURE_WIDTH / 2f

private const val HALF_RIPPLE = HeatHaze.RIPPLE_MILLIS / 2

/** The heat haze bends the picture over the places in the heat picture, and only above them. */
class HeatHazeEffectTest {
  private fun heatOf(vararg hot: Pair<Int, Int>, heat: Int = HeatHaze.MAX_HEAT): Image {
    val bytes = ByteArray(TILES * TILES)
    hot.forEach { (x, y) -> bytes[y * TILES + x] = heat.toByte() }
    return Image.makeRaster(
      ImageInfo(TILES, TILES, ColorType.ALPHA_8, ColorAlphaType.PREMUL),
      bytes,
      TILES,
    )
  }

  private fun hazeOf(heat: Image, millis: Int): HeatHazeEffect =
    HeatHazeEffect().also { it.look = HazeLook(heat, 0f, 0f, TILE, millis) }

  private fun halves(haze: HeatHazeEffect?): PixelMap =
    pictureWith(listOfNotNull(haze?.effect)) {
      drawRect(Color.Black, size = Size(BORDER, size.height))
      drawRect(Color.White, Offset(BORDER, 0f), Size(size.width - BORDER, size.height))
    }

  private fun PixelMap.rows(from: Int, until: Int): List<List<Color>> =
    (from until until).map { row(it) }

  private val plain = halves(null)
  private val fire = heatOf(FIRE_X to FIRE_Y)
  private val bent = halves(hazeOf(fire, 0))
  private val rowsAboveFire = (FIRE_Y - 1) * TILE.toInt() until FIRE_Y * TILE.toInt()

  @Test
  fun `bends the picture one tile above a fire`() {
    assertThat(bent.rows(rowsAboveFire.first, rowsAboveFire.last + 1))
      .isNotEqualTo(plain.rows(rowsAboveFire.first, rowsAboveFire.last + 1))
  }

  @Test
  fun `bends it differently half a ripple later`() {
    val later = halves(hazeOf(fire, HALF_RIPPLE))

    assertThat(later.rows(rowsAboveFire.first, rowsAboveFire.last + 1))
      .isNotEqualTo(bent.rows(rowsAboveFire.first, rowsAboveFire.last + 1))
  }

  @Test
  fun `bends it the same a whole ripple later`() {
    val later = halves(hazeOf(fire, HeatHaze.RIPPLE_MILLIS))

    assertThat(later.rows(0, PICTURE_HEIGHT)).isEqualTo(bent.rows(0, PICTURE_HEIGHT))
  }

  @Test
  fun `bends the picture at the fire itself`() {
    val fireRows = FIRE_Y * TILE.toInt() until (FIRE_Y + 1) * TILE.toInt()

    assertThat(bent.rows(fireRows.first, fireRows.last + 1))
      .isNotEqualTo(plain.rows(fireRows.first, fireRows.last + 1))
  }

  @Test
  fun `leaves the walls of a power plant straight`() {
    val plant = heatOf(FIRE_X to FIRE_Y, heat = HeatHaze.PLANT_HEAT)
    val plantRows = FIRE_Y * TILE.toInt() until (FIRE_Y + 1) * TILE.toInt()

    assertThat(halves(hazeOf(plant, 0)).rows(plantRows.first, plantRows.last + 1))
      .isEqualTo(plain.rows(plantRows.first, plantRows.last + 1))
  }

  @Test
  fun `bends the picture one tile above a power plant`() {
    val plant = heatOf(FIRE_X to FIRE_Y, heat = HeatHaze.PLANT_HEAT)

    assertThat(halves(hazeOf(plant, 0)).rows(rowsAboveFire.first, rowsAboveFire.last + 1))
      .isNotEqualTo(plain.rows(rowsAboveFire.first, rowsAboveFire.last + 1))
  }

  @Test
  fun `leaves everything below the fire`() {
    val below = (FIRE_Y + 1) * TILE.toInt()

    assertThat(bent.rows(below, PICTURE_HEIGHT)).isEqualTo(plain.rows(below, PICTURE_HEIGHT))
  }

  @Test
  fun `leaves everything far above the fire`() {
    val far = (FIRE_Y - HeatHaze.RISE_TILES) * TILE.toInt()

    assertThat(bent.rows(0, far)).isEqualTo(plain.rows(0, far))
  }

  @Test
  fun `leaves the picture without heat`() {
    assertThat(halves(hazeOf(heatOf(), 0)).rows(0, PICTURE_HEIGHT))
      .isEqualTo(plain.rows(0, PICTURE_HEIGHT))
  }

  @Test
  fun `leaves a uniform color as it is`() {
    val gray =
      pictureWith(listOf(hazeOf(fire, 0).effect)) { drawRect(Color(0xff808080), size = size) }

    assertThat(gray.rows(0, PICTURE_HEIGHT).flatten()).containsOnly(Color(0xff808080))
  }

  @Test
  fun `follows the origin of the map on the screen`() {
    val scrolled = HeatHazeEffect().also { it.look = HazeLook(fire, 0f, -TILE, TILE, 0) }
    val oldPlace = FIRE_Y * TILE.toInt() until (FIRE_Y + 1) * TILE.toInt()

    // the fire is a tile higher on the screen, so its old place lies below it
    assertThat(halves(scrolled).rows(oldPlace.first, oldPlace.last + 1))
      .isEqualTo(plain.rows(oldPlace.first, oldPlace.last + 1))
  }
}
