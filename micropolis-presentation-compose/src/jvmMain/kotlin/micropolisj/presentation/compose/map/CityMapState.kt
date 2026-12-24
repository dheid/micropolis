package micropolisj.presentation.compose.map

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.Clock
import java.util.Random
import java.util.function.Consumer
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.CityRect
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.setting.InterpolationMode
import micropolisj.foundation.timing.Scheduler
import micropolisj.foundation.view.MapSource
import micropolisj.gameplay.setting.Tuning
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.chalk.ChalkBoard
import micropolisj.presentation.client.forecast.PreviewMode
import micropolisj.presentation.client.map.MapInput
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.map.MapToolLayer
import micropolisj.presentation.client.map.MapView
import micropolisj.presentation.client.maplook.FireworkShow
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.client.maplook.StillPlume
import micropolisj.presentation.client.maplook.TileTint
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.client.maplook.effect.CityMood
import micropolisj.presentation.client.maplook.effect.EffectScreen
import micropolisj.presentation.client.maplook.effect.MapEffects
import micropolisj.presentation.client.maplook.effect.MiniMapLook
import micropolisj.presentation.client.maplook.effect.ViewGlider
import micropolisj.presentation.client.maplook.light.BuildingShadow
import micropolisj.presentation.client.maplook.light.CloudCourse
import micropolisj.presentation.client.maplook.light.DayLightClock
import micropolisj.presentation.client.maplook.light.LightLevel
import micropolisj.presentation.client.maplook.light.LightMix
import micropolisj.presentation.client.maplook.light.ShapedLight
import micropolisj.presentation.client.maplook.light.SunLight
import micropolisj.presentation.client.maplook.motion.BuildFeedback
import micropolisj.presentation.client.maplook.motion.ChimneySmoke
import micropolisj.presentation.client.maplook.motion.FireSparks
import micropolisj.presentation.client.maplook.motion.GrowthSparkles
import micropolisj.presentation.client.maplook.motion.MonsterSteps
import micropolisj.presentation.client.maplook.motion.SpriteTrails
import micropolisj.presentation.client.maplook.motion.StadiumFlashes
import micropolisj.presentation.client.maplook.motion.TornadoDebris
import micropolisj.presentation.client.maplook.motion.Wildlife
import micropolisj.presentation.client.maplook.motion.curve.SpriteMotion
import micropolisj.presentation.client.maplook.motion.curve.SpritePoses
import micropolisj.presentation.client.maplook.zone.GrowthWatch
import micropolisj.presentation.client.maplook.zone.ZoneStep
import micropolisj.presentation.client.particle.ParticleMix
import micropolisj.presentation.client.particle.ParticleSource
import micropolisj.presentation.client.query.ZoneAnswers
import micropolisj.presentation.client.query.ZoneQueryBoard
import micropolisj.presentation.client.setting.BuildingEffect
import micropolisj.presentation.client.setting.EffectSwitch
import micropolisj.presentation.client.setting.MapEffect
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.effect.ColorGradeEffect
import micropolisj.presentation.compose.effect.MapPostEffect
import micropolisj.presentation.compose.effect.ShockWaveEffect
import micropolisj.presentation.compose.effect.glowEffect
import micropolisj.presentation.compose.effect.tiltShiftEffect
import micropolisj.presentation.compose.motion.FrameCountingSource
import micropolisj.presentation.compose.motion.HeatHazeEffect
import micropolisj.presentation.compose.motion.PlantPicture
import micropolisj.presentation.compose.motion.RotorImages

/**
 * The large map of [city] as the composable [CityMap] shows it: the part shown ([view]), what moves
 * on it ([motion]), the cursor and the preview of the tools ([tools]), how its pictures are scaled
 * and what the input is handed to. The front end reads and changes it on the UI thread only. What
 * moves between two frames follows [millis], the time of the computer unless a film sets its own.
 */
public class CityMapState
@JvmOverloads
constructor(
  city: MapSource,
  tileSize: Int,
  scheduler: Scheduler,
  clock: Clock = Clock.systemDefaultZone(),
  internal val millis: () -> Long = { System.nanoTime() / NANOS_PER_MILLI },
) : EffectScreen {
  private val frames = TileFrames.load()
  private var shownPictures: MapPictures by mutableStateOf(picturesOf(GraphicsSet.classic()))
  private var layer: MapLayer? = null

  /** The part of the map that is shown. */
  public val view: MapView = MapView(city.tiles().width, city.tiles().height, tileSize)

  /** The bolt of zones without power and the shake of an earthquake. */
  public val motion: MapMotion = MapMotion(scheduler) { zone -> layer?.redraw(zone.x, zone.y) }

  /** The answer of the last query, shown on the map beside its place. */
  public val query: ZoneQueryBoard = ZoneQueryBoard()

  /** The forecast of a building, which a card on the map offers to build. */
  public var previews: PreviewMode? by mutableStateOf(null)

  /**
   * Where the map asks what lies under the keyboard cursor, so that it can tell a screen reader.
   */
  public var zoneAnswers: ZoneAnswers? = null

  /**
   * Where the map asks which zones no road touches, to mark them with a sign; it asks again after
   * the city changed.
   */
  public var roadlessZones: (() -> List<CityLocation>)? by mutableStateOf(null)

  /** How often the map was asked to take the focus. */
  internal var focusCalls: Int by mutableStateOf(0)
    private set

  /** Gives the keys back to the map, for example when a notice over it closes. */
  public fun takeFocus() {
    focusCalls++
  }

  /** The cursor and the preview of the tools, which the tools show through it. */
  public val tools: MapToolLayer = MapToolLayer()

  /** The city whose map is shown. */
  public var city: MapSource by mutableStateOf(city)
    private set

  /** Whether the haze of the pollution lies over the map. */
  public var smog: Boolean by mutableStateOf(false)

  /** Whether open water glints and swells; it needs a GPU and follows the tile loops. */
  public var waterShimmer: Boolean by mutableStateOf(false)

  /** Whether flood water churns with pale foam; it needs a GPU and follows the tile loops. */
  public var floodAnimation: Boolean by mutableStateOf(false)

  /** Whether the sprites glide from their last position to the new one instead of jumping. */
  public var smoothSprites: Boolean by mutableStateOf(false)

  /** Whether the airplane and the helicopter look larger the higher they fly; it needs a GPU. */
  public var spriteHeightScale: Boolean by mutableStateOf(false)

  /** Run over the tiles and sprites, one after the other, when a GPU draws. */
  internal var postEffects: List<MapPostEffect> by mutableStateOf(emptyList())

  /** The ring of the running shock wave. */
  internal val shockWave by lazy { ShockWaveEffect() }
  private var isWaveRunning = false

  /** Whether an explosion sends a shock wave over the map. */
  public var shockWaves: Boolean by mutableStateOf(false)

  private val tiltShiftLens by lazy { tiltShiftEffect() }
  private var isTiltShiftOn by mutableStateOf(false)

  private val bloom by lazy { glowEffect() }
  private var isGlowOn by mutableStateOf(false)

  /** Whether the bright pixels of the map bloom. */
  public var glow: Boolean
    get() = isGlowOn
    set(value) {
      isGlowOn = value
      arrangeEffects()
    }

  /** Whether the map looks like a model seen through a tilt-shift lens. */
  public var tiltShift: Boolean
    get() = isTiltShiftOn
    set(value) {
      isTiltShiftOn = value
      arrangeEffects()
    }

  /** Puts the running shock wave into the effects or takes it out. */
  internal fun showShockWave(running: Boolean) {
    if (running != isWaveRunning) {
      isWaveRunning = running
      arrangeEffects()
    }
  }

  /**
   * Lists the effects that are switched on, in their fixed order: shock wave, ripple, moonlight,
   * glow, tilt shift, heat haze. Every switch calls it.
   */
  private fun arrangeEffects() {
    postEffects =
      listOfNotNull(
        shockWave.effect.takeIf { isWaveRunning },
        bloom.takeIf { isGlowOn },
        tiltShiftLens.takeIf { isTiltShiftOn },
        heatHazeEffect.effect.takeIf { isHazeShown },
        colorGrade.effect.takeIf { isMoodOn },
      )
  }

  /** Whether fireworks celebrate a city that reaches a new class. */
  public var celebrations: Boolean by mutableStateOf(false)

  /** The running fireworks. */
  internal var fireworks: FireworkShow? by mutableStateOf(null)

  /** Starts the fireworks, or starts them anew, unless they are off or motion is reduced. */
  public fun celebrate() {
    if (celebrations && !isMotionReduced) {
      fireworks = FireworkShow.randomFrom(Random(FireworkShow.SEED))
    }
  }

  /** Whether small cars drive on the roads in place of the classic traffic tiles. */
  public var drivingCars: Boolean by mutableStateOf(false)

  /** How the tiles and sprites are scaled to the zoom level. */
  public var interpolationMode: InterpolationMode by mutableStateOf(InterpolationMode.BILINEAR)

  /** The balancing values of the city, for the prices in the pie menu. */
  public var tuning: Tuning by mutableStateOf(Tuning.DEFAULT)

  /** Recolors the tiles; a new tint draws the atlas and the map anew. */
  public var tint: TileTint by mutableStateOf(TileTints.none())

  /**
   * The pictures the map draws from; a new set draws the atlas and the map anew and lets go of the
   * pictures of the previous one.
   */
  public var graphics: GraphicsSet
    get() = sheets.set
    set(value) {
      if (value != sheets.set) {
        shownPictures = picturesOf(value)
      }
    }

  /** The tile sheets of [graphics]. */
  internal val sheets: TileSheets
    get() = shownPictures.ghosts.sheets

  /** The sprites and the planned tiles of [graphics]. */
  internal val pictures: MapPictures
    get() = shownPictures

  private fun picturesOf(set: GraphicsSet): MapPictures =
    MapPictures(
      SpriteImages(set),
      GhostTiles(frames, TileSheets(set)),
      rotors = RotorImages(set),
      plant = PlantPicture(set),
    )

  /** The particles that lie over the map; none are drawn without one. */
  public var particles: ParticleSource? by mutableStateOf(null)

  /** Whether the particles move, which only the state of the game decides. */
  public var particlesRunning: Boolean by mutableStateOf(false)

  /** Whether no particle is drawn, because the player asked for less motion. */
  internal var isMotionReduced: Boolean by mutableStateOf(false)
    private set

  /** The notes drawn on the map with chalk; they last as long as the city is shown. */
  public val chalk: ChalkBoard = ChalkBoard()

  /** What the mouse, the wheel and the keys on the map are handed to, once the window has it. */
  public var input: MapInput? by mutableStateOf(null)

  /** Whether the pointer is over the map, so that Space drags it. */
  public var isPointerInside: Boolean = false
    internal set

  /** Shows the map of another city; the map stops listening to the previous one. */
  public fun showCity(newCity: MapSource) {
    view.showMap(newCity.tiles().width, newCity.tiles().height)
    query.dismiss()
    chalk.wipe()
    city = newCity
    tilesReplaced()
  }

  /** Stops the shake and the glide and lets the bolt of zones without power show steadily. */
  public fun setReducedMotion(reduced: Boolean) {
    motion.setReducedMotion(reduced)
    isMotionReduced = reduced
    if (!reduced) {
      dropSparkles()
    }
    if (reduced) {
      particlesRunning = false
      fireworks = null
    }
    layer?.drawAll()
  }

  // outlives the layers, or the sprites would jump when the tint changes and the tiles are drawn
  // anew
  private val spriteMotion = SpriteMotion()

  /** The tiles of [shown], drawn once, which the map then keeps up to date. */
  internal fun layerOf(shown: MapSource, withoutCars: Boolean = false): MapLayer =
    MapLayer(
        shown,
        motion,
        frames,
        sheets,
        tint,
        withoutCars,
        ::tileChanged,
        ::tilesReplaced,
        millis,
        spriteMotion = spriteMotion,
      )
      .also { layer = it }

  /** The layer is not drawn any more. */
  internal fun release(released: MapLayer) {
    released.release()
    if (layer === released) {
      layer = null
    }
  }

  /**
   * How the pictures are scaled to the tiles on the screen, at every zoom level: the display may
   * scale tiles of the size of the pictures too.
   */
  internal val scaling: MapScaling
    get() =
      if (interpolationMode == InterpolationMode.BILINEAR) {
        MapScaling.SMOOTH
      } else {
        MapScaling.PIXELATED
      }

  /** Whether brightness and hue of land, woods and water drift over large patches; needs a GPU. */
  public var groundVariation: Boolean by mutableStateOf(false)

  /**
   * Whether soft smoke rises from working coal power plants and industrial zones; it needs a GPU.
   */
  public var chimneySmoke: Boolean by mutableStateOf(false)

  /** The seed of the random wind of the smoke, so that it looks the same every time. */
  private val smokeSeed = 1211L

  private val chimneys by lazy { ChimneySmoke({ this.city.tiles() }, view, Random(smokeSeed)) }

  /** The seed of the random scatter of the sparks, so that it looks the same every time. */
  private val sparkSeed = 1220L

  private val sparks by lazy { FireSparks({ this.city.tiles() }, view, Random(sparkSeed)) }

  /**
   * What the particle layer draws: [particles] and the smoke of the chimneys, as far as its switch
   * is on and [gpu] is there; none if there is nothing. Later effects append their source here.
   */
  internal fun particlesToShow(gpu: Boolean): ParticleSource? {
    val sources =
      listOfNotNull(
        particles,
        smokeSource.takeIf { chimneySmoke && gpu },
        sparks.takeIf { fireLight && gpu },
        trails.takeIf { spriteTrails && gpu },
        birds.takeIf { wildlife && gpu },
        flashes.takeIf { wildlife && gpu },
        feedbackSource.takeIf { isFeedbackOn && gpu },
        growth.takeIf { isGrowthOn && gpu },
        debris.takeIf { disasterEffects && gpu },
        steps.takeIf { disasterEffects && gpu },
      )
    return if (sources.size > 1) ParticleMix(sources) else sources.firstOrNull()
  }

  /**
   * Asked while the modern map is drawn, for the chimneys where the moving smoke shows, which get
   * no still plume: those the smoke serves in this view while it runs, and those with a puff still
   * in the air.
   */
  internal fun movingSmoke(gpu: Boolean): () -> (Int, Int) -> Boolean = {
    if (chimneySmoke && gpu && !isMotionReduced) {
      chimneys.takeStock(particlesRunning)
      chimneys::smokesAt
    } else {
      NO_MOVING_SMOKE
    }
  }

  /** How often the smoke of a chimney left behind ended, which draws the still plumes again. */
  internal var smokeTrailsEnded: Int by mutableIntStateOf(0)
    private set

  private val smokeSource by lazy {
    FrameCountingSource(chimneys) { smokeTrailsEnded = chimneys.trailsEnded }
  }

  /** How often the date changed on a map with still plumes, which draws them again. */
  internal var plumeDates: Int by mutableIntStateOf(0)
    private set

  /**
   * Whether the borders between land, woods and water wander instead of following the grid of
   * tiles; needs a GPU.
   */
  public var softBorders: Boolean by mutableStateOf(false)

  /**
   * Whether the crowns of trees sway in the wind; it needs a GPU and follows the tile loops, so it
   * draws no frame of its own and stands still with reduced motion.
   */
  public var swayingTrees: Boolean by mutableStateOf(false)

  /**
   * Whether the blades of the powered wind power plants turn; it needs a GPU, draws its frames only
   * while such a plant is in view, and the plant shows its painted picture with reduced motion.
   */
  public var turningRotors: Boolean by mutableStateOf(false)
  /**
   * Whether now and then a glint of the sun runs over the panels of the powered solar power plants;
   * it needs a GPU, draws its frames only while a glint crosses a plant in view and the game runs,
   * and shows none at night or with reduced motion.
   */
  public var panelGlints: Boolean by mutableStateOf(false)

  /**
   * Whether colored beams sweep over the powered open-air stage at night; it needs a GPU, draws its
   * frames only while such a stage is in view and the game runs, and the beams stand still with
   * reduced motion.
   */
  public var stageLights: Boolean by mutableStateOf(false)

  /** Whether every fire lights its surroundings with a flickering glow and throws sparks; GPU. */
  public var fireLight: Boolean by mutableStateOf(false)

  private val dayLightClock = DayLightClock(clock, scheduler) { dayLightMix = it }
  private var isDayLightOn = false

  /**
   * The light of the day the tile shader draws with, or null while [dayLight] is off. A new one
   * changes no tint, so the atlas of the map is not built anew.
   */
  public var dayLightMix: LightMix? by mutableStateOf(null)
    private set

  /**
   * Whether the light of the map follows the local time of the computer, not that of the city: cool
   * at dawn, clear by day, red at dusk and blue at night. It is right at once and changes at the
   * next step of the day. The tile shader draws it, so it needs a GPU and is left out without one.
   */
  public var dayLight: Boolean
    get() = isDayLightOn
    set(value) {
      isDayLightOn = value
      dayLightMix = null
      dayLightClock.setActive(value)
    }

  /** Tells the map that the date of the city changed, which is when a zone may have got power. */
  public fun showDate() {
    // a factory loses its power without a new tile, which its still plume would not see
    if (StillPlume.belongsTo(graphics)) {
      plumeDates++
    }
    // a zone gets its power without a new tile, which the light picture would not see
    if (nightLights) {
      layer?.lights?.markAll()
    }
    if (darkWithoutPower) {
      layer?.windows?.markAll()
    }
  }

  /**
   * Whether the map is dark, so that cars switch their headlights on: with the light of the day
   * from its phase, otherwise from the night tint.
   */
  internal fun isNight(gpu: Boolean): Boolean {
    val mix = dayLightMix
    if (gpu && mix != null) {
      return dayLightClock.isNight
    }
    return tint === NightTint.night()
  }

  /**
   * Whether the ship leaves a wake, the airplane a trail and the helicopter dust on the ground; it
   * needs a GPU, and the traces follow the sprites as they glide.
   */
  public var spriteTrails: Boolean by mutableStateOf(false)

  /** How far the sprites have glided, in thousandths, which the map sets while it is shown. */
  internal var glidePermille: () -> Int = { FULL_GLIDE }

  private val trails by lazy {
    SpriteTrails(
      { this.city.sprites().get() },
      { this.city.tiles() },
      view,
      drawnSprites,
    ) {
      glidePermille()
    }
  }

  /**
   * How the sprites of [shown] are drawn: on curves while they glide, else as the simulation placed
   * them.
   */
  internal fun spritePosesOf(shown: MapLayer?): SpritePoses =
    shown?.spriteMotion?.takeIf { smoothSprites && !isMotionReduced } ?: straightSprites

  private val straightSprites = SpritePoses(SpritePoses::straight)

  // as the layer shown now draws them, for the traces that follow the sprites
  private val drawnSprites = SpritePoses { sprite, permille ->
    spritePosesOf(layer).poseOf(sprite, permille)
  }

  /** Whether a sprite is shown that leaves traces, so that frames are needed to make them. */
  internal fun spritesLeaveTraces(): Boolean = spriteTrails && trails.isLeavingTraces()

  /**
   * Whether street lamps and floodlights light the night, fading in with the dusk; it needs a GPU
   * and draws no frame of its own.
   */
  public var nightLights: Boolean by mutableStateOf(false)

  /** How far the lights burn, from 0 by day to 1 at night; see [LightLevel]. */
  internal fun lightLevel(gpu: Boolean): Float {
    val mix = dayLightMix
    if (gpu && mix != null) {
      return LightLevel.forMix(mix)
    }
    return if (gpu && tint === NightTint.night()) 1f else 0f
  }

  /**
   * Whether the lights of the night are mirrored in the water, with a waver; it works only while
   * [nightLights] is on and it is night, needs a GPU and draws ten frames a second while lit water
   * may be in view. With reduced motion the reflection stands still.
   */
  public var waterMirror: Boolean by mutableStateOf(false)

  /**
   * Whether flocks of birds cross woods and water now and then and camera flashes sparkle in the
   * full stadium; it needs a GPU.
   */
  public var wildlife: Boolean by mutableStateOf(false)

  /**
   * Whether a thin line of foam swells and ebbs on the water along every shore; it needs a GPU,
   * follows the tile loops, so it draws no frame of its own, and stands still at half strength with
   * reduced motion.
   */
  public var surf: Boolean by mutableStateOf(false)

  /**
   * Whether tall buildings throw a soft shadow onto their neighbors, from the upper left; it needs
   * a GPU, follows the tiles, so it draws no frame of its own, and weakens with the low sun of dawn
   * and dusk and is gone at night.
   */
  public var buildingShadows: Boolean by mutableStateOf(false)

  /**
   * Whether the preview of a tool glows with a soft outline that pulses where the tool can build
   * and shows a hatched fill with a broken outline where it cannot; it needs a GPU, pulses only
   * while the game runs and stands still at full strength with reduced motion.
   */
  public var glowingPreview: Boolean by mutableStateOf(false)

  /** How strong the shadows are, from 0 at night to 1 by day; see [BuildingShadow]. */
  internal fun shadowLevel(gpu: Boolean): Float {
    val mix = dayLightMix
    return when {
      !gpu -> 0f
      mix != null -> BuildingShadow.forMix(mix)
      tint === NightTint.night() -> 0f
      else -> 1f
    }
  }

  /**
   * Whether light and shadow follow the shapes of the buildings; it needs a GPU and a set with
   * height pictures, follows the tiles and the light of the day, so it draws no frame of its own,
   * and is gone at night.
   */
  public var shapedLight: Boolean by mutableStateOf(false)

  /** How the sun lights the shapes now, or null while there is nothing to draw. */
  internal fun sunLight(gpu: Boolean): SunLight? {
    val mix = dayLightMix
    return when {
      !gpu || !shapedLight -> null
      mix != null -> ShapedLight.forMix(mix)
      tint === NightTint.night() -> null
      else -> ShapedLight.byDay()
    }?.takeUnless { it.isDark }
  }

  /**
   * Whether a narrow soft shade darkens the foot of everything that stands up and the land along
   * the water, from the heights of the tiles; it needs a GPU, shows by night too and follows the
   * tiles, so it draws no frame of its own.
   */
  public var contactShadows: Boolean by mutableStateOf(false)

  /** The seed of the random flocks, so that the birds fly the same way every time. */
  private val birdSeed = 1215L

  private val birds by lazy { Wildlife({ this.city.tiles() }, view, Random(birdSeed)) }

  private val flashes by lazy { StadiumFlashes({ this.city.tiles() }, view, Random(birdSeed)) }

  /** Whether ships, planes and helicopters cast a shadow; a GPU blurs it. */
  public var spriteShadows: Boolean by mutableStateOf(false)

  /** Whether a shader draws the mini map (#1235). */
  public var gpuMiniMap: Boolean by mutableStateOf(false)

  /**
   * The look of the mini map, or null while the switch is off: lit like the large map (the light of
   * the day, else the night tint), and moving only while the particles run and motion is not
   * reduced. The overlays and the legend keep their colors; the mini map leaves the tint out there.
   */
  public fun miniMapLook(): MiniMapLook? {
    if (!gpuMiniMap) {
      return null
    }
    val mix = dayLightMix
    val light =
      when {
        mix != null -> MiniMapLook.ofMix(mix)
        tint === NightTint.night() -> MiniMapLook.night()
        else -> MiniMapLook.neutral()
      }
    return light.withMoving(particlesRunning && !isMotionReduced)
  }

  /**
   * Whether the large map shows flow lines along busy roads while the traffic map is shown (#1230).
   */
  public var flowLines: Boolean by mutableStateOf(false)

  /** Whether the small map shows the traffic map right now; the window tells the large map. */
  public var trafficMapShown: Boolean by mutableStateOf(false)

  /** Whether the large map draws flow lines along its busy roads. */
  internal fun showsFlowLines(gpu: Boolean): Boolean = flowLines && trafficMapShown && gpu

  /** Whether the overlay sections of the mini map are blended instead of drawn as squares. */
  public var smoothOverlay: Boolean by mutableStateOf(false)

  /** The shadow the scene draws: none, plain without a GPU, blurred with one. */
  internal fun spriteShadow(gpu: Boolean): SpriteShadow =
    when {
      !spriteShadows -> SpriteShadow.NONE
      gpu -> SpriteShadow.SOFT
      else -> SpriteShadow.HARD
    }

  /**
   * Hands the switches of the player to the effects above, as far as the state of the game allows.
   */
  public val effects: MapEffects = MapEffects(this)

  /**
   * Switches one effect of [MapEffect]; a new constant needs its branch here, which the compiler
   * demands.
   */
  override fun show(effect: EffectSwitch, shown: Boolean) {
    when (effect) {
      MapEffect.NIGHT_LOOK -> tint = if (shown) NightTint.night() else TileTints.none()
      MapEffect.SPRITE_SHADOWS -> spriteShadows = shown
      MapEffect.SMOOTH_SPRITES -> smoothSprites = shown
      MapEffect.SMOG -> smog = shown
      MapEffect.WATER_SHIMMER -> waterShimmer = shown
      MapEffect.TILT_SHIFT -> tiltShift = shown
      MapEffect.GLOW -> glow = shown
      MapEffect.SHOCK_WAVES -> shockWaves = shown
      MapEffect.SMOOTH_OVERLAYS -> smoothOverlay = shown
      MapEffect.FIREWORKS -> celebrations = shown
      MapEffect.FLOOD_ANIMATION -> floodAnimation = shown
      MapEffect.DRIVING_CARS -> drivingCars = shown
      MapEffect.GROUND_VARIATION -> groundVariation = shown
      MapEffect.SOFT_BORDERS -> softBorders = shown
      MapEffect.SPRITE_HEIGHT_SCALE -> spriteHeightScale = shown
      MapEffect.CHIMNEY_SMOKE -> chimneySmoke = shown
      MapEffect.SWAYING_TREES -> swayingTrees = shown
      BuildingEffect.TURNING_ROTORS -> turningRotors = shown
      BuildingEffect.PANEL_GLINTS -> panelGlints = shown
      BuildingEffect.STAGE_LIGHTS -> stageLights = shown
      MapEffect.FIRE_LIGHT -> fireLight = shown
      MapEffect.DAY_LIGHT -> dayLight = shown
      MapEffect.SPRITE_TRAILS -> spriteTrails = shown
      MapEffect.NIGHT_LIGHTS -> nightLights = shown
      MapEffect.WATER_MIRROR -> waterMirror = shown
      MapEffect.WILDLIFE -> wildlife = shown
      MapEffect.SURF -> surf = shown
      MapEffect.BUILD_FEEDBACK -> buildFeedback = shown
      MapEffect.GROWTH_SPARKLES -> growthSparkles = shown
      MapEffect.BUILDING_SHADOWS -> buildingShadows = shown
      MapEffect.SHAPED_LIGHT -> shapedLight = shown
      MapEffect.DISASTER_EFFECTS -> disasterEffects = shown
      MapEffect.CONTACT_SHADOWS -> contactShadows = shown
      MapEffect.PREVIEW_GLOW -> glowingPreview = shown
      MapEffect.WATER_DEPTH -> waterDepth = shown
      MapEffect.VIEW_GLIDE -> glidingView = shown
      MapEffect.CLOUD_SHADOWS -> cloudShadows = shown
      MapEffect.CALM_ZOOM_OUT -> calmZoomOut = shown
      MapEffect.BLENDED_ANIMATIONS -> blendedAnimations = shown
      MapEffect.DARK_WITHOUT_POWER -> showDarkWithoutPower(shown)
      MapEffect.GPU_MINI_MAP -> gpuMiniMap = shown
      MapEffect.HEAT_HAZE -> heatHaze = shown
      MapEffect.MOOD_COLORS -> moodColors = shown
      MapEffect.HIGH_CLOUDS -> highClouds = shown
      MapEffect.SMOOTH_PIXEL_ART -> smoothPixelArt = shown
      MapEffect.FLOW_LINES -> flowLines = shown
    }
  }

  override fun showWatched(watched: Boolean) {
    dayLightClock.setWatched(watched)
  }

  override fun showMotion(moving: Boolean) {
    particlesRunning = moving
    if (moving) {
      dropSparkles()
    }
  }

  private var isFeedbackOn by mutableStateOf(false)

  /** The seed of the random dust, so that it looks the same every time. */
  private val dustSeed = 1216L

  private val feedback by lazy { BuildFeedback(view, Random(dustSeed)) }

  /** How often the dust and the bounce took a step, which the map reads to draw them anew. */
  internal var feedbackFrames: Int by mutableIntStateOf(0)
    private set

  /** How often a tool was answered, which starts the frames of the particles after they rested. */
  internal var feedbackCalls: Int by mutableIntStateOf(0)
    private set

  private val feedbackSource by lazy { FrameCountingSource(feedback) { feedbackFrames++ } }

  /**
   * Whether a tool that builds or bulldozes is answered with a puff of dust and a small bounce of
   * its tiles; it needs a GPU and draws frames only while the dust lives. Switching it off drops
   * what lives.
   */
  public var buildFeedback: Boolean
    get() = isFeedbackOn
    set(value) {
      if (!value) {
        feedback.clear()
      }
      isFeedbackOn = value
    }

  /**
   * Tells the map that [tool] was used successfully on the tiles of [area], which it answers with
   * dust and a bounce unless the effect is off, motion is reduced or the game does not run. It
   * never asks the city.
   */
  public fun toolApplied(tool: MicropolisTool, area: CityRect) {
    if (isFeedbackOn && particlesRunning && !isMotionReduced) {
      feedback.applied(tool, area)
      feedbackCalls++
    }
  }

  /** The bounces to draw, or null while the effect is off, there is no GPU or nothing moves. */
  internal fun bouncesToShow(gpu: Boolean): BuildFeedback? = feedback.takeIf {
    isFeedbackOn && gpu && particlesRunning && !isMotionReduced
  }

  private val growthWatch = GrowthWatch({ this.city.tiles() }, view)

  /**
   * Hears of each zone in view that grew higher than it has been since the city was opened, whether
   * the sparkles show or not. Setting it remembers the tiles as they are.
   */
  public var growthListener: Consumer<CityLocation>? = null
    set(value) {
      growthWatch.restart()
      field = value
    }

  /** Whether a bird of a flock that shows is over that tile. */
  public fun hasBirdAt(x: Int, y: Int): Boolean = wildlife && birds.isBirdAt(x, y)

  private var isGrowthOn by mutableStateOf(false)

  /** The seed of the random scatter of the sparkles, so that it looks the same every time. */
  private val growthSeed = 1217L

  private val growth by lazy { GrowthSparkles(view, Random(growthSeed)) }

  /** How often a rested source of sparkles got new ones, which wakes the particle layer. */
  internal var growthCalls: Int by mutableIntStateOf(0)
    private set

  /**
   * Whether little sparkles rise over a zone that grows to a higher density and a gray puff sinks
   * over one that declines; it needs a GPU and draws frames only while they live.
   */
  public var growthSparkles: Boolean
    get() = isGrowthOn
    set(value) {
      if (value != isGrowthOn) {
        isGrowthOn = value
        growth.restart()
      }
    }

  /**
   * The layer of the map reports a changed tile. A zone in view that grew higher than ever is told
   * to [growthListener]. A zone that grew or declined is answered with sparkles, unless the effect
   * is off, motion is reduced or the game does not run. The tile is compared with the one
   * remembered, and the engine is never asked.
   */
  internal fun tileChanged(x: Int, y: Int) {
    val step = growthWatch.tileChanged(x, y)
    if (step == ZoneStep.GREW_HIGHER) {
      growthListener?.accept(CityLocation(x, y))
    }
    if (isGrowthOn && particlesRunning && !isMotionReduced) {
      val wasResting = growth.isSettled
      growth.zoneChanged(x, y, step)
      if (wasResting && !growth.isSettled) {
        growthCalls++
      }
    }
  }

  /** The tiles of the layer were replaced as a whole, which is no growth. */
  internal fun tilesReplaced() {
    growthWatch.restart()
    dropSparkles()
  }

  private fun dropSparkles() {
    if (isGrowthOn) {
      growth.restart()
    }
  }

  /**
   * Whether the tornado whirls dust and debris, the monster stirs rings of foam or dust with its
   * steps and radioactive tiles glow green; it needs a GPU, and the glow stands still with reduced
   * motion.
   */
  public var disasterEffects: Boolean by mutableStateOf(false)

  private val debris by lazy {
    TornadoDebris(
      { this.city.sprites().get() },
      view,
      drawnSprites,
    ) {
      glidePermille()
    }
  }

  private val steps by lazy {
    MonsterSteps({ this.city.sprites().get() }, { this.city.tiles() }, view) { glidePermille() }
  }

  /** Whether a tornado or a monster is shown, so that frames are needed to draw its traces. */
  internal fun disasterInSight(): Boolean =
    disasterEffects && !(debris.isSettled() && steps.isSettled())

  /**
   * Whether the water is light and green at the shore and darkens toward deep blue away from it,
   * and by day small points of sunlight glitter on it; it needs a GPU. The glitter draws ten frames
   * a second while water is in view by day and stands still with reduced motion.
   */
  public var waterDepth: Boolean by mutableStateOf(false)

  /**
   * How strong the glitter on the water is, from 0 at night and with reduced motion to 1 by day.
   */
  internal fun glitterLevel(gpu: Boolean): Float =
    if (gpu && !isMotionReduced) 1f - lightLevel(gpu) else 0f

  /**
   * Whether the view glides when the player zooms or scrolls with the keys; it needs a GPU and
   * jumps with reduced motion.
   */
  public var glidingView: Boolean by mutableStateOf(false)

  /** What moves the view of the zoom steps and the keys, by glides while [glidingView] is on. */
  public val glide: ViewGlider = ViewGlider(view)

  /** Where the clouds have drifted to; it stays when the city is replaced. */
  internal val clouds: CloudCourse = CloudCourse()

  /**
   * Whether soft shadows of clouds drift slowly over the map, as on a summer day; it needs a GPU,
   * draws four frames a second while the sun shines and the game runs, weakens with the low sun of
   * dawn and dusk and is gone at night. With reduced motion the shadows stand still.
   */
  public var cloudShadows: Boolean by mutableStateOf(false)

  /**
   * Whether the map zoomed out below tiles of 16 screen pixels is averaged over the pixels that
   * fall into one screen pixel instead of picking one, so that fine patterns stop shimmering while
   * the player scrolls; it needs a GPU and costs up to 16 reads per screen pixel at the smallest
   * tiles.
   */
  public var calmZoomOut: Boolean by mutableStateOf(false)

  /**
   * Whether smoke, fire, the fountain and the other loops that flow blend from one image to the
   * next between two steps instead of jumping; it needs a GPU, draws 20 frames a second while such
   * a tile is in view and the game runs, and jumps as before with reduced motion.
   */
  public var blendedAnimations: Boolean by mutableStateOf(false)

  /**
   * Whether the map is only framed for a picture, as in photo mode: no tool is used, and neither
   * the cursor nor the tool preview shows.
   */
  public var framing: Boolean by mutableStateOf(false)

  /**
   * Whether the windows of a building without power stay dark at night, so that a blackout is a
   * dark hole in the lit city, and blink on when the power arrives; it needs a GPU. The blackout
   * stays with reduced motion, only the blink is left out, and no frame is drawn while the game is
   * paused or the window is hidden.
   */
  public var darkWithoutPower: Boolean by mutableStateOf(false)

  private fun showDarkWithoutPower(shown: Boolean) {
    darkWithoutPower = shown
    if (shown) {
      layer?.windows?.markAll()
    }
  }

  /**
   * Whether the air above fires and power plants shimmers: the picture behind it wobbles faintly,
   * as over a hot road. It needs a GPU, bends the map only (never the interface), runs at 15 frames
   * a second while a hot tile is in view and the game runs, and is left out with reduced motion.
   */
  public var heatHaze: Boolean by mutableStateOf(false)

  /** The haze over the hot tiles, which the effects list holds while one is in view. */
  internal val heatHazeEffect by lazy { HeatHazeEffect() }
  private var isHazeShown by mutableStateOf(false)

  /** Puts the haze into the effects while a hot tile is in view, or takes it out. */
  internal fun showHeatHaze(shown: Boolean) {
    if (shown != isHazeShown) {
      isHazeShown = shown
      arrangeEffects()
    }
  }

  /** The color grade of the map: the look shown now and the look it eases toward. */
  internal val colorGrade by lazy { ColorGradeEffect() }
  private var isMoodOn by mutableStateOf(false)

  /** Whether the colors of the map follow the mood of the city; it needs a GPU. */
  public var moodColors: Boolean
    get() = isMoodOn
    set(value) {
      isMoodOn = value
      arrangeEffects()
    }

  /** The look the colors of the map ease toward, which follows the last score shown. */
  public val moodTarget: CityMood
    get() = colorGrade.target

  /** Tells the map the city score of the evaluation, from 0 to 1000, which sets the mood. */
  public fun showMood(score: Int) {
    colorGrade.target = CityMood.forScore(score)
  }

  /**
   * Whether a thin haze and a few clouds lie over the map when it is zoomed far out, as if the eye
   * rose into the sky; the clouds drift with the cloud shadows in the wind of the city, move faster
   * than the map when it scrolls and clear away around the pointer. It needs a GPU and is gone from
   * tiles of 16 screen pixels up; with reduced motion or a paused game the clouds stand still.
   */
  public var highClouds: Boolean by mutableStateOf(false)

  /**
   * Whether the zoomed-in map redraws its pixel art with smooth edges: the tile shader samples the
   * tile pictures with the xBR upscaler instead of sharp bilinear, the sprites get the same through
   * a shader of their own. It is a way of sampling, so it works with every tint and effect; it
   * needs a GPU, keeps sharp bilinear for the dithered woods (`UpscaleChoice`) and below tiles of
   * 24 screen pixels, and reads 21 pixels of the tile pictures per screen pixel.
   */
  public var smoothPixelArt: Boolean by mutableStateOf(false)

  private companion object {
    const val NANOS_PER_MILLI = 1_000_000L
    const val FULL_GLIDE = 1000
  }
}
