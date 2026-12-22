package micropolisj.presentation.compose.light

import androidx.compose.ui.graphics.toPixelMap
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.maplook.light.DayLight
import micropolisj.presentation.client.maplook.light.DayPhase
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.map.tile.TileAtlas
import micropolisj.presentation.compose.registerGraphics
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The atlases of the light of the day are built once each, ahead of the frame that needs them. */
class LightAtlasesTest {
  private val frames = TileFrames.load()
  private val built = Collections.synchronizedList(mutableListOf<DayPhase>())

  private fun atlasOf(phase: DayPhase): TileAtlas {
    registerGraphics()
    return TileAtlas(frames, TileSheets(), DayLight.tintOf(phase))
  }

  private fun atlases() = LightAtlases { phase ->
    built.add(phase)
    atlasOf(phase)
  }

  @Test
  fun `builds an atlas once`() {
    val atlases = atlases()

    assertThat(atlases.of(DayPhase.NIGHT)).isSameAs(atlases.of(DayPhase.NIGHT))
  }

  @Test
  fun `gives a thread that asks during a build the atlas of that build`() {
    val entered = CountDownLatch(1)
    val release = CountDownLatch(1)
    val atlases = LightAtlases { phase ->
      entered.countDown()
      release.await()
      atlasOf(phase)
    }
    Executors.newFixedThreadPool(2).use { threads ->
      val first = threads.submit<TileAtlas> { atlases.of(DayPhase.NIGHT) }
      entered.await()
      val second = threads.submit<TileAtlas> { atlases.of(DayPhase.NIGHT) }
      release.countDown()

      assertThat(second.get()).isSameAs(first.get())
    }
  }

  @Test
  fun `prepares every phase, the one needed first and then those that follow`() {
    runBlocking { atlases().prepare(DayPhase.DUSK) }

    assertThat(built).containsExactly(DayPhase.DUSK, DayPhase.NIGHT, DayPhase.DAWN, DayPhase.DAY)
  }

  @Test
  fun `draws from what was prepared`() {
    val atlases = atlases()
    runBlocking { atlases.prepare(DayPhase.DAWN) }

    atlases.of(DayPhase.NIGHT)

    assertThat(built).containsExactlyInAnyOrder(*DayPhase.values())
  }

  @Test
  fun `builds no further atlas once cancelled`() {
    lateinit var job: Job
    val atlases = LightAtlases { phase ->
      built.add(phase)
      job.cancel()
      atlasOf(phase)
    }

    runBlocking { job = launch { atlases.prepare(DayPhase.DAWN) } }

    assertThat(built).containsExactly(DayPhase.DAWN)
  }

  @Test
  fun `prepares off the test thread the same pixels as built here`() {
    val atlases = atlases()
    Executors.newSingleThreadExecutor().use { thread ->
      thread.submit { runBlocking { atlases.prepare(DayPhase.DAWN) } }.get()
    }

    assertThat(atlases.of(DayPhase.NIGHT).image.toPixelMap().buffer)
      .isEqualTo(atlasOf(DayPhase.NIGHT).image.toPixelMap().buffer)
  }
}
