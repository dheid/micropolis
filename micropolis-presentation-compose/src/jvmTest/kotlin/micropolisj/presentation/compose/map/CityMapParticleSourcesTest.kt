package micropolisj.presentation.compose.map

import java.util.Random
import micropolisj.gameplay.City
import micropolisj.presentation.client.particle.ParticleMix
import micropolisj.presentation.compose.effect.fallingField
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The particle layer of the map draws the particles that were set and the smoke together. */
class CityMapParticleSourcesTest {
  private val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)

  @Test
  fun `shows nothing while nothing is set and the smoke is off`() {
    assertThat(state.particlesToShow(gpu = true)).isNull()
  }

  @Test
  fun `shows the particles that were set alone while the smoke is off`() {
    val weather = fallingField()
    state.particles = weather

    assertThat(state.particlesToShow(gpu = true)).isSameAs(weather)
  }

  @Test
  fun `shows the smoke alone`() {
    state.chimneySmoke = true

    assertThat(state.particlesToShow(gpu = true))
      .isNotNull()
      .isNotInstanceOf(ParticleMix::class.java)
  }

  @Test
  fun `adds the smoke to the particles that were set`() {
    state.particles = fallingField()
    state.chimneySmoke = true

    assertThat(state.particlesToShow(gpu = true)).isInstanceOf(ParticleMix::class.java)
  }

  @Test
  fun `leaves the smoke out without a GPU`() {
    state.chimneySmoke = true

    assertThat(state.particlesToShow(gpu = false)).isNull()
  }

  @Test
  fun `shows the sparks of the fires alone`() {
    state.fireLight = true

    assertThat(state.particlesToShow(gpu = true))
      .isNotNull()
      .isNotInstanceOf(ParticleMix::class.java)
  }

  @Test
  fun `adds the sparks to the smoke`() {
    state.chimneySmoke = true
    state.fireLight = true

    assertThat(state.particlesToShow(gpu = true)).isInstanceOf(ParticleMix::class.java)
  }

  @Test
  fun `leaves the sparks out without a GPU`() {
    state.fireLight = true

    assertThat(state.particlesToShow(gpu = false)).isNull()
  }

  @Test
  fun `shows the traces of the sprites alone`() {
    state.spriteTrails = true

    assertThat(state.particlesToShow(gpu = true))
      .isNotNull()
      .isNotInstanceOf(ParticleMix::class.java)
  }

  @Test
  fun `adds the traces to the smoke`() {
    state.chimneySmoke = true
    state.spriteTrails = true

    assertThat(state.particlesToShow(gpu = true)).isInstanceOf(ParticleMix::class.java)
  }

  @Test
  fun `leaves the traces out without a GPU`() {
    state.spriteTrails = true

    assertThat(state.particlesToShow(gpu = false)).isNull()
  }

  @Test
  fun `shows the birds and the flashes of the stadium together`() {
    state.wildlife = true

    assertThat(state.particlesToShow(gpu = true)).isInstanceOf(ParticleMix::class.java)
  }

  @Test
  fun `leaves the birds and the flashes out without a GPU`() {
    state.wildlife = true

    assertThat(state.particlesToShow(gpu = false)).isNull()
  }
}
