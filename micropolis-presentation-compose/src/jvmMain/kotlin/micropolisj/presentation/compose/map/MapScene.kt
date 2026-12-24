package micropolisj.presentation.compose.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.PlannedTilesView
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.client.chalk.ChalkLine
import micropolisj.presentation.client.map.ToolMark
import micropolisj.presentation.client.maplook.TileTint
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.client.maplook.TrafficFlow
import micropolisj.presentation.client.maplook.light.LightMix
import micropolisj.presentation.client.maplook.light.SunLight
import micropolisj.presentation.client.maplook.motion.BuildFeedback
import micropolisj.presentation.client.maplook.motion.curve.SpritePoses
import micropolisj.presentation.compose.map.layers.MapGroup
import micropolisj.presentation.compose.motion.PanelGlints
import micropolisj.presentation.compose.motion.StageLightSweep
import micropolisj.presentation.compose.route.RoutePath

/** No chimney shows moving smoke. */
internal val NO_MOVING_SMOKE: (Int, Int) -> Boolean = { _, _ -> false }

/**
 * What the large map shows at one moment: the part of the map from [originX] and [originY] in
 * pixels of tiles [tileSize] large, the tiles of [layer], the [sprites], the [cursor] of the tool,
 * the tiles a stroke would build ([preview]) and the [chalk] drawn over it; [rowOffset] moves a row
 * of tiles sideways in an earthquake, [scaling] scales the pictures. With [tilesByShader] the tiles
 * are drawn by one shader from their numbers and the atlas instead of from the chunks; the shake
 * keeps the chunks. With [waterShimmer] the shader lets open water glint, with [floodAnimation]
 * flood water churn, with [swayingTrees] woods sway. [glidePermille] is how far the sprites have
 * glided from their last position to the new one, 1000 where they stand at the new one, and
 * [spritePoses] where and how each is drawn then. With [spriteHeightScale] flying sprites look
 * larger the higher they fly. With [fireLight] every fire adds a warm glow, flickering as it does
 * [fireMillis] milliseconds after the start. With [light] the shader draws the tiles in the light
 * of that moment of the day; the sprites follow it, or, without it, the [tint] of the map. With
 * [nightLights] the lamps and floodlights add their light, [lightLevel] of it (0 to 1). With [surf]
 * foam lies on the water of the shore tiles. The [bounces] that run scale the tiles of their area
 * once more over the map. With [buildingShadows] tall buildings throw a shadow onto their
 * neighbors, [shadowLevel] of its full strength (0 to 1). With a [sunLight] light and shadow follow
 * the shapes that the height pictures of the set tell. With [radiation] radioactive tiles add a
 * green glow that pulses as it does [radiationMillis] milliseconds after the start. With
 * [previewGlow] the cursor of a tool glows in an outline that pulses as it does [previewMillis]
 * milliseconds after the start, and a spot the tool cannot build on is hatched. With
 * [blendedAnimations] the loops that flow are drawn [blendShare] (0 to 1) of the way to their next
 * image. With [smoothPixelArt] tiles and sprites of 24 screen pixels and more are redrawn with
 * smooth edges by the xBR upscaler. With a [flow] picture dashes run along the busy roads of the
 * traffic map, [flowPhase] (0 to 1) of the way through their period. With a [route] the map shows
 * the trips of the queried zone as a line over everything but the chalk. The road tiles of [reach],
 * which a station tool in hand would protect, are marked with dots. Both marks are drawn in
 * [markColor]. Each zone of [roadlessZones] carries the sign of a missing road, under these marks.
 * The clouds and their shadows lie [cloudShift] tiles from where they started, and the crowns of
 * the trees lean to [treeLean] (`TreeSway.leanOf`). With [stillPlumes] each smoking chimney gets a
 * still plume, unless [movingSmoke] tells that its moving smoke shows, which a picture drawn apart
 * from the window has not. A [layer] that shows towers gets their rotors, turned as far as
 * [rotorMillis] after the start. With [roofedCars] the [cars] have the roof of those painted on the
 * roads of the modern mode.
 *
 * What the clocks, the tool and the chalk change is asked for when a pass uses it, so that a map
 * drawn in groups redraws a group only for what it shows (see [MapGroup]).
 */
internal class MapScene(
  val layer: MapLayer,
  spriteSource: () -> Array<SpriteView>,
  val originX: Int,
  val originY: Int,
  val tileSize: Int,
  val rowOffset: (Int) -> Int,
  private val cursorOf: () -> ToolMark?,
  private val previewOf: () -> PlannedTilesView?,
  private val chalkOf: () -> List<ChalkLine>,
  val scaling: MapScaling,
  val tilesByShader: Boolean = false,
  val spriteShadows: SpriteShadow = SpriteShadow.NONE,
  val smog: ImageBitmap? = null,
  val smogByShader: Boolean = false,
  val cars: TrafficFlow? = null,
  val night: Boolean = false,
  val waterShimmer: Boolean = false,
  val floodAnimation: Boolean = false,
  private val glideClock: () -> Int = { 1000 },
  val spritePoses: SpritePoses = SpritePoses(SpritePoses::straight),
  val spriteHeightScale: Boolean = false,
  val groundVariation: Boolean = false,
  val softBorders: Boolean = false,
  val swayingTrees: Boolean = false,
  val fireLight: Boolean = false,
  private val fireClock: () -> Int = { 0 },
  val light: LightMix? = null,
  val tint: TileTint = TileTints.none(),
  val nightLights: Boolean = false,
  val lightLevel: Float = 0f,
  val waterMirror: Boolean = false,
  private val mirrorClock: () -> Int = { 0 },
  val surf: Boolean = false,
  val bounces: BuildFeedback? = null,
  val buildingShadows: Boolean = false,
  val shadowLevel: Float = 0f,
  val sunLight: SunLight? = null,
  val radiation: Boolean = false,
  private val radiationClock: () -> Int = { 0 },
  val contactShadows: Boolean = false,
  val previewGlow: Boolean = false,
  private val previewClock: () -> Int = { 0 },
  val waterDepth: Boolean = false,
  val glitterLevel: Float = 0f,
  private val glitterClock: () -> Int = { 0 },
  val cloudShadows: Boolean = false,
  private val cloudShiftOf: () -> Offset = { Offset.Zero },
  val calmZoomOut: Boolean = false,
  val blendedAnimations: Boolean = false,
  private val blendShareOf: () -> Float = { 0f },
  val darkWindows: Boolean = false,
  val highClouds: Boolean = false,
  val smoothPixelArt: Boolean = false,
  val flow: ImageBitmap? = null,
  private val flowPhaseOf: () -> Float = { 0f },
  val route: RoutePath? = null,
  val markColor: Color = Color.Unspecified,
  private val reachOf: () -> Set<CityLocation> = { emptySet() },
  private val roadlessZonesOf: () -> List<CityLocation> = { emptyList() },
  private val rotorClock: () -> Int = { 0 },
  val panelGlints: PanelGlints? = null,
  val stageLights: StageLightSweep? = null,
  val stillPlumes: Boolean = false,
  val roofedCars: Boolean = false,
  val movingSmoke: () -> (Int, Int) -> Boolean = { NO_MOVING_SMOKE },
  private val treeLeanOf: () -> Int = { 0 },
) {
  val sprites: Array<SpriteView> by lazy(LazyThreadSafetyMode.NONE, spriteSource)

  val cursor: ToolMark?
    get() = cursorOf()

  val preview: PlannedTilesView?
    get() = previewOf()

  val chalk: List<ChalkLine>
    get() = chalkOf()

  val rotorMillis: Int
    get() = rotorClock()

  val glidePermille: Int
    get() = glideClock()

  val fireMillis: Int
    get() = fireClock()

  val mirrorMillis: Int
    get() = mirrorClock()

  val radiationMillis: Int
    get() = radiationClock()

  val previewMillis: Int
    get() = previewClock()

  val glitterMillis: Int
    get() = glitterClock()

  val cloudShift: Offset
    get() = cloudShiftOf()

  val treeLean: Int
    get() = treeLeanOf()

  val blendShare: Float
    get() = blendShareOf()

  val flowPhase: Float
    get() = flowPhaseOf()

  val reach: Set<CityLocation>
    get() = reachOf()

  val roadlessZones: List<CityLocation>
    get() = roadlessZonesOf()
}
