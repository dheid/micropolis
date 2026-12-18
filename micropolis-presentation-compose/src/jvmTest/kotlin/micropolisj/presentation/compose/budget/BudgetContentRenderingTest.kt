package micropolisj.presentation.compose.budget

import androidx.compose.ui.ImageComposeScene
import java.io.File
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.testing.OtherThread
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private const val WIDTH = 680
private const val HEIGHT = 520
private val SHOTS = File("build/reports/compose-shots")

/**
 * Renders the budget form off screen in each theme and keeps the pictures in
 * `build/reports/compose-shots/`, so that a pull request can show them without starting the game.
 */
class BudgetContentRenderingTest {
  private fun render(theme: InterfaceTheme): Bitmap {
    val scene =
      ImageComposeScene(WIDTH, HEIGHT) {
        MicropolisTheme(theme) {
          BudgetContent(
            texts = TEXTS,
            taxRate = 7,
            taxRevenue = "§1,234",
            onTaxRate = {},
            funds = listOf(FundItem("Transport Fund", 80, "§300", "§240")),
            onFund = { _, _ -> },
            balance = listOf(BalanceColumnItem("Period Ending", listOf("Opening Cash"))),
            autoBudget = false,
            onAutoBudget = {},
            paused = false,
            onPaused = {},
            onReset = {},
            onApply = {},
            onCancel = {},
          )
        }
      }
    val bitmap = Bitmap.makeFromImage(scene.render())
    SHOTS.mkdirs()
    val png = scene.render().encodeToData(EncodedImageFormat.PNG)
    File(SHOTS, "budget-$theme.png").writeBytes(checkNotNull(png).bytes)
    scene.close()
    return bitmap
  }

  @Test
  fun drawsTheSameOnAnotherThread() {
    val here = pixels(render(InterfaceTheme.LIGHT))

    assertThat(OtherThread.call { pixels(render(InterfaceTheme.LIGHT)) }).isEqualTo(here)
  }

  private fun pixels(bitmap: Bitmap): ByteArray = checkNotNull(bitmap.readPixels())

  @Test
  fun drawsTheFormOverTheWholeArea() {
    val bitmap = render(InterfaceTheme.LIGHT)

    assertThat(listOf(bitmap.width, bitmap.height)).containsExactly(WIDTH, HEIGHT)
  }

  @Test
  fun drawsTheThemesInDifferentColors() {
    val light = render(InterfaceTheme.LIGHT).getColor(0, 0)
    val dark = render(InterfaceTheme.DARK).getColor(0, 0)

    assertThat(light).isNotEqualTo(dark)
  }
}
