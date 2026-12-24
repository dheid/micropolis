package micropolisj.presentation.compose.picture

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import java.util.Locale
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.MapState
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.foundation.timing.ScheduledTask
import micropolisj.foundation.timing.Scheduler
import micropolisj.foundation.view.MapSource
import micropolisj.gameplay.setting.GameMode
import micropolisj.gameplay.view.CityEventSource
import micropolisj.presentation.client.budget.BudgetForm
import micropolisj.presentation.client.district.Districts
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.graph.GraphBoard
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.maplook.StillPlume
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.client.minimap.DistrictShades
import micropolisj.presentation.client.minimap.WeakPointMap
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.query.ZoneQueryBoard
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.budget.BudgetScreen
import micropolisj.presentation.compose.evaluation.EvaluationScreen
import micropolisj.presentation.compose.graph.GraphChartWithMoments
import micropolisj.presentation.compose.graph.GraphColors
import micropolisj.presentation.compose.map.GhostTiles
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.MapPictures
import micropolisj.presentation.compose.map.MapScaling
import micropolisj.presentation.compose.map.MapScene
import micropolisj.presentation.compose.map.QueryOverlay
import micropolisj.presentation.compose.map.SpriteImages
import micropolisj.presentation.compose.map.ViewSnapshot
import micropolisj.presentation.compose.map.drawMap
import micropolisj.presentation.compose.messages.MessageText
import micropolisj.presentation.compose.minimap.MiniMapPicture
import micropolisj.presentation.compose.query.PlacePicture

private const val MARK_WIDTH = 2f
private val MARK = Color.Magenta
private val THEME = InterfaceTheme.LIGHT
private const val MINI_MAP_TILE = 3
private const val BUDGET_WIDTH = 720
private const val EVALUATION_WIDTH = 280
private const val GRAPHS_WIDTH = 480
private const val GRAPHS_HEIGHT = 300
private const val ZONE_TILE = 16
// the card fits beside the place in the middle
private const val ZONE_COLUMNS = 72
private const val ZONE_ROWS = 36
private const val MESSAGES_WIDTH = 400
private const val MESSAGES_HEIGHT = 32

/**
 * A rectangle of [width] by [height] tiles from the tile at [x] and [y], each [tileSize] pixels.
 */
public data class MapSection(
  val x: Int,
  val y: Int,
  val width: Int,
  val height: Int,
  val tileSize: Int,
)

/**
 * The pictures of the headless playtest, drawn with the composables of the game into a PNG file and
 * without a window. The same city gives the same picture on a machine; texts are drawn in the
 * default font of Skia, which the system provides.
 */
public object PlaytestPictures {

  /**
   * The tiles of [section] with the sprites of [city] in the pictures of [graphics], the tile
   * [mark] framed if there is one.
   */
  @JvmStatic
  public fun map(
    city: MapSource,
    section: MapSection,
    mark: CityLocation?,
    graphics: GraphicsSet = GraphicsSet.classic(),
  ): ByteArray {
    val tile = section.tileSize
    return renderPng(section.width * tile, section.height * tile) {
      // the pictures are made inside the scene, because Compose registers its graphics with the
      // first scene of the JVM and an image made before it fails
      val scene = remember { sceneOf(city, section, graphics) }
      val pictures = remember { picturesOf(graphics) }
      Canvas(Modifier.fillMaxSize()) {
        drawMap(scene, pictures, 1f)
        mark?.let { frame(it, section) }
      }
    }
  }

  /** The whole [city] in the map [state], three pixels for each tile. */
  @JvmStatic
  public fun miniMap(
    city: MapSource,
    state: MapState,
    graphics: GraphicsSet = GraphicsSet.classic(),
    mode: GameMode = GameMode.CLASSIC,
    railsCountAsRoads: Boolean = false,
  ): ByteArray =
    renderPng(city.tiles().width * MINI_MAP_TILE, city.tiles().height * MINI_MAP_TILE) {
      MiniMapPicture(
        city,
        state,
        frame = null,
        modifier = Modifier.fillMaxSize(),
        graphics = graphics,
        districts =
          if (state == MapState.DISTRICT_OVERLAY)
            DistrictShades.shadesOf(Districts.divide(city.tiles()))
          else emptyList(),
        weakPoints =
          WeakPointMap.forMap(state, mode) { railsCountAsRoads }
            .map { it.marks().apply(city.tiles()) }
            .orElse(emptyList()),
      )
    }

  /** The budget [form] with the balance of the last years, its options and the loan. */
  @JvmStatic
  public fun budget(form: BudgetForm, locale: Locale): ByteArray =
    renderPanel(BUDGET_WIDTH, 0, locale) {
      BudgetScreen(form.model, form.options, form.loan, onClose = {})
    }

  /** The public opinion and the statistics of [model], which follows [events]. */
  @JvmStatic
  public fun evaluation(
    model: EvaluationModel,
    events: CityEventSource,
    locale: Locale,
  ): ByteArray = renderPanel(EVALUATION_WIDTH, 0, locale) { EvaluationScreen(model, events) }

  /** The plot of the graphs of [board]. */
  @JvmStatic
  public fun graphs(board: GraphBoard, locale: Locale): ByteArray =
    renderFixedPanel(GRAPHS_WIDTH, GRAPHS_HEIGHT, locale) {
      GraphChartWithMoments(board.view(), GraphColors.forTheme(THEME), Modifier.fillMaxSize())
    }

  /**
   * The map around [place] with the card of the answer in [board] beside it, as the game shows a
   * query.
   */
  @JvmStatic
  public fun zone(
    city: MapSource,
    board: ZoneQueryBoard,
    place: CityLocation,
    locale: Locale,
    graphics: GraphicsSet = GraphicsSet.classic(),
  ): ByteArray {
    val columns = minOf(ZONE_COLUMNS, city.tiles().width)
    val rows = minOf(ZONE_ROWS, city.tiles().height)
    val section =
      MapSection(
        (place.x - columns / 2).coerceIn(0, city.tiles().width - columns),
        (place.y - rows / 2).coerceIn(0, city.tiles().height - rows),
        columns,
        rows,
        ZONE_TILE,
      )
    val view =
      ViewSnapshot(
        section.x * ZONE_TILE,
        section.y * ZONE_TILE,
        ZONE_TILE,
        columns * ZONE_TILE,
        rows * ZONE_TILE,
        columns,
        rows,
      )
    return renderFixedPanel(view.width, view.height, locale) {
      val scene = remember { sceneOf(city, section, graphics) }
      val pictures = remember { picturesOf(graphics) }
      Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) { drawMap(scene, pictures, 1f) }
        QueryOverlay(board, mutableStateOf(view), 1f) {
          PlacePicture(it, city.tiles(), pictures.ghosts.sheets)
        }
      }
    }
  }

  /** The lines of [log], at least a line high. */
  @JvmStatic
  public fun messages(log: MessageLog, locale: Locale): ByteArray =
    // a plain column: the lazy list of the screen keeps layout state that belongs to one thread
    renderPanel(MESSAGES_WIDTH, MESSAGES_HEIGHT, locale) {
      Column { log.lines().forEach { MessageText(it) } }
    }
}

private fun frames(): TileFrames = TileFrames.load()

private fun picturesOf(graphics: GraphicsSet): MapPictures =
  MapPictures(SpriteImages(graphics), GhostTiles(frames(), TileSheets(graphics)))

private fun sceneOf(city: MapSource, section: MapSection, graphics: GraphicsSet): MapScene {
  val tile = section.tileSize
  val sheets = TileSheets(graphics)
  return MapScene(
    layer = MapLayer(city, stillMotion(), frames(), sheets, TileTints.none()),
    spriteSource = { city.sprites().get() },
    originX = section.x * tile,
    originY = section.y * tile,
    tileSize = tile,
    rowOffset = { 0 },
    cursorOf = { null },
    previewOf = { null },
    chalkOf = { emptyList() },
    scaling = if (tile == sheets.tileSize) MapScaling.PIXELATED else MapScaling.SMOOTH,
    // no smoke moves in a picture
    stillPlumes = StillPlume.belongsTo(graphics),
  )
}

// no zone blinks in a picture
private fun stillMotion(): MapMotion {
  val timer = Scheduler { _, _ -> ScheduledTask {} }
  val motion = MapMotion(timer) {}
  motion.setReducedMotion(true)
  return motion
}

// the frame of the Swing picture: two pixels, one inside the tile edge
private fun androidx.compose.ui.graphics.drawscope.DrawScope.frame(
  mark: CityLocation,
  section: MapSection,
) {
  val tile = section.tileSize
  translate(-(section.x * tile).toFloat(), -(section.y * tile).toFloat()) {
    drawRect(
      MARK,
      Offset(mark.x * tile + 1f, mark.y * tile + 1f),
      Size(tile - 1f, tile - 1f),
      style = Stroke(MARK_WIDTH),
    )
  }
}
