package micropolisj.presentation.compose.map

import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.client.setting.BuildingEffect
import micropolisj.presentation.client.setting.EffectSwitch
import micropolisj.presentation.client.setting.MapEffect
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

/** The effects of the modern mode, switched one by one through [CityMapState.show]. */
class CityMapEffectSwitchTest {
  private val city = builtCity()
  private val state = CityMapState(city.mapSource, TILE, StoppedTimer)

  /** What each effect changes on the state, read back. */
  private fun isShown(state: CityMapState, effect: EffectSwitch): Boolean =
    when (effect) {
      MapEffect.NIGHT_LOOK -> state.tint === NightTint.night()
      MapEffect.SPRITE_SHADOWS -> state.spriteShadows
      MapEffect.SMOOTH_SPRITES -> state.smoothSprites
      MapEffect.SMOG -> state.smog
      MapEffect.WATER_SHIMMER -> state.waterShimmer
      MapEffect.TILT_SHIFT -> state.tiltShift
      MapEffect.GLOW -> state.glow
      MapEffect.SHOCK_WAVES -> state.shockWaves
      MapEffect.SMOOTH_OVERLAYS -> state.smoothOverlay
      MapEffect.FIREWORKS -> state.celebrations
      MapEffect.FLOOD_ANIMATION -> state.floodAnimation
      MapEffect.DRIVING_CARS -> state.drivingCars
      MapEffect.GROUND_VARIATION -> state.groundVariation
      MapEffect.SOFT_BORDERS -> state.softBorders
      MapEffect.SPRITE_HEIGHT_SCALE -> state.spriteHeightScale
      MapEffect.CHIMNEY_SMOKE -> state.chimneySmoke
      MapEffect.SWAYING_TREES -> state.swayingTrees
      BuildingEffect.TURNING_ROTORS -> state.turningRotors
      BuildingEffect.PANEL_GLINTS -> state.panelGlints
      BuildingEffect.STAGE_LIGHTS -> state.stageLights
      MapEffect.FIRE_LIGHT -> state.fireLight
      MapEffect.DAY_LIGHT -> state.dayLight
      MapEffect.SPRITE_TRAILS -> state.spriteTrails
      MapEffect.NIGHT_LIGHTS -> state.nightLights
      MapEffect.WATER_MIRROR -> state.waterMirror
      MapEffect.WILDLIFE -> state.wildlife
      MapEffect.SURF -> state.surf
      MapEffect.BUILD_FEEDBACK -> state.buildFeedback
      MapEffect.GROWTH_SPARKLES -> state.growthSparkles
      MapEffect.BUILDING_SHADOWS -> state.buildingShadows
      MapEffect.SHAPED_LIGHT -> state.shapedLight
      MapEffect.DISASTER_EFFECTS -> state.disasterEffects
      MapEffect.CONTACT_SHADOWS -> state.contactShadows
      MapEffect.PREVIEW_GLOW -> state.glowingPreview
      MapEffect.WATER_DEPTH -> state.waterDepth
      MapEffect.VIEW_GLIDE -> state.glidingView
      MapEffect.CLOUD_SHADOWS -> state.cloudShadows
      MapEffect.CALM_ZOOM_OUT -> state.calmZoomOut
      MapEffect.BLENDED_ANIMATIONS -> state.blendedAnimations
      MapEffect.DARK_WITHOUT_POWER -> state.darkWithoutPower
      MapEffect.GPU_MINI_MAP -> state.gpuMiniMap
      MapEffect.HEAT_HAZE -> state.heatHaze
      MapEffect.MOOD_COLORS -> state.moodColors
      MapEffect.HIGH_CLOUDS -> state.highClouds
      MapEffect.SMOOTH_PIXEL_ART -> state.smoothPixelArt
      MapEffect.FLOW_LINES -> state.flowLines
    }

  /** One test per effect, so that a new effect is covered as soon as it has a constant. */
  private fun perEffect(check: (EffectSwitch) -> Unit): List<DynamicTest> =
    EffectSwitch.all().map { effect ->
      DynamicTest.dynamicTest(effect.name()) {
        // each effect gets a state of its own
        check(effect)
      }
    }

  @TestFactory
  fun switchesEveryEffectOn(): List<DynamicTest> = perEffect { effect ->
    val fresh = CityMapState(city.mapSource, TILE, StoppedTimer)
    fresh.show(effect, true)

    assertThat(isShown(fresh, effect)).isTrue()
  }

  @TestFactory
  fun switchesEveryEffectOffAgain(): List<DynamicTest> = perEffect { effect ->
    val fresh = CityMapState(city.mapSource, TILE, StoppedTimer)
    fresh.show(effect, true)
    fresh.show(effect, false)

    assertThat(isShown(fresh, effect)).isFalse()
  }

  @TestFactory
  fun switchesNoOtherEffectOn(): List<DynamicTest> = perEffect { effect ->
    val fresh = CityMapState(city.mapSource, TILE, StoppedTimer)
    fresh.show(effect, true)

    assertThat(EffectSwitch.all().filter { it != effect && isShown(fresh, it) }).isEmpty()
  }

  @Test
  fun letsTheParticlesMove() {
    state.showMotion(true)

    assertThat(state.particlesRunning).isTrue()
  }

  @Test
  fun stopsTheParticles() {
    state.showMotion(true)
    state.showMotion(false)

    assertThat(state.particlesRunning).isFalse()
  }

  @Test
  fun drawsNoShadowWhileTheSwitchIsOff() {
    assertThat(state.spriteShadow(true)).isEqualTo(SpriteShadow.NONE)
  }

  @Test
  fun blursTheShadowWithAGpu() {
    state.show(MapEffect.SPRITE_SHADOWS, true)

    assertThat(state.spriteShadow(true)).isEqualTo(SpriteShadow.SOFT)
  }

  @Test
  fun drawsAPlainShadowWithoutAGpu() {
    state.show(MapEffect.SPRITE_SHADOWS, true)

    assertThat(state.spriteShadow(false)).isEqualTo(SpriteShadow.HARD)
  }

  @Test
  fun showsTheSwitchesOfThePlayerInTheModernMode() {
    state.effects.showOptions(setOf(MapEffect.SMOG), false, GameMode.MODERN)

    assertThat(state.smog).isTrue()
  }

  @Test
  fun showsNoEffectInTheClassicMode() {
    state.effects.showOptions(setOf(MapEffect.SMOG), false, GameMode.CLASSIC)

    assertThat(state.smog).isFalse()
  }

  @Test
  fun letsTheParticlesMoveInTheModernMode() {
    state.effects.showOptions(emptySet(), false, GameMode.MODERN)

    assertThat(state.particlesRunning).isTrue()
  }
}
