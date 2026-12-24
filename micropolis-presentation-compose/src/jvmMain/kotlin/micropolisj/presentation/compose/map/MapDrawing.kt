package micropolisj.presentation.compose.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import kotlin.math.ceil
import kotlin.math.floor
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.PlannedTilesView
import micropolisj.foundation.map.TileConstants
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.client.map.ToolMark
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.maplook.SpriteAltitude
import micropolisj.presentation.client.maplook.TileTint
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.client.maplook.UpscaleChoice
import micropolisj.presentation.client.maplook.light.Altitude
import micropolisj.presentation.client.maplook.light.DayLight
import micropolisj.presentation.client.maplook.light.LightMix
import micropolisj.presentation.client.maplook.motion.curve.SpritePose
import micropolisj.presentation.client.maplook.motion.curve.SpritePoses
import micropolisj.presentation.client.maplook.terrain.ZoomOutSampling
import micropolisj.presentation.compose.GamePicture
import micropolisj.presentation.compose.effect.drawCars
import micropolisj.presentation.compose.effect.drawGroundVariation
import micropolisj.presentation.compose.effect.drawSmogByShader
import micropolisj.presentation.compose.effect.drawSmogPicture
import micropolisj.presentation.compose.effect.drawWaterDepth
import micropolisj.presentation.compose.flow.FlowShading
import micropolisj.presentation.compose.light.CloudSky
import micropolisj.presentation.compose.light.drawAddedLights
import micropolisj.presentation.compose.light.drawBuildingShadows
import micropolisj.presentation.compose.light.drawCloudShadows
import micropolisj.presentation.compose.light.drawContactShadows
import micropolisj.presentation.compose.light.drawHighClouds
import micropolisj.presentation.compose.light.drawShapedLight
import micropolisj.presentation.compose.map.layers.MapGroup
import micropolisj.presentation.compose.motion.PlantPicture
import micropolisj.presentation.compose.motion.RotorImages
import micropolisj.presentation.compose.motion.drawPanelGlints
import micropolisj.presentation.compose.motion.drawPreviewGlow
import micropolisj.presentation.compose.motion.drawRotors
import micropolisj.presentation.compose.motion.drawStageLights
import micropolisj.presentation.compose.roadsign.drawRoadSign
import micropolisj.presentation.compose.roadsign.drawSiteSigns
import micropolisj.presentation.compose.route.drawReach
import micropolisj.presentation.compose.route.drawRoute

/** The planned tile where nothing is planned. */
private val CLEAR = TileConstants.CLEAR.toInt()

private const val PERMILLE = 1000f

private const val OUTER_LINE = 4f
private const val INNER_LINE = 2f

/** The pictures the map draws besides its tiles. */
internal class MapPictures(
  val sprites: SpriteImages,
  val ghosts: GhostTiles,
  val flowLines: FlowShading = FlowShading(),
  val rotors: RotorImages = RotorImages(),
  val plant: PlantPicture = PlantPicture(),
)

/**
 * Draws [scene] as the Swing map did, a pixel of the map [pixelScale] pixels of the screen large:
 * the tiles, the planned tiles over them, the sprites, the chalk and the cursor of the tool on top.
 */
internal fun DrawScope.drawMap(scene: MapScene, pictures: MapPictures, pixelScale: Float) {
  for (group in MapGroup.entries) {
    drawGroup(group, scene, pictures, pixelScale)
  }
}

/**
 * The picture of the city, the tiles and the sprites, which a post effect may change. Together with
 * [drawMapMarks] above it shows what [drawMap] draws, except that the planned tiles lie over the
 * sprites, because they must stay out of the effect.
 */
internal fun DrawScope.drawMapGround(scene: MapScene, pictures: MapPictures, pixelScale: Float) {
  for (group in MapGroup.entries.filterNot { it.isAboveEffects }) {
    drawGroup(group, scene, pictures, pixelScale)
  }
}

/** The planned tiles, the chalk and the cursor of the tool, which stay sharp above an effect. */
internal fun DrawScope.drawMapMarks(scene: MapScene, pictures: MapPictures, pixelScale: Float) {
  for (group in MapGroup.entries.filter { it.isAboveEffects }) {
    drawGroup(group, scene, pictures, pixelScale)
  }
}

/** The passes of [group], in their order; every pass of the map is in exactly one group. */
internal fun DrawScope.drawGroup(
  group: MapGroup,
  scene: MapScene,
  pictures: MapPictures,
  pixelScale: Float,
) {
  inMapPixels(scene, pixelScale) {
    when (group) {
      MapGroup.TILES -> {
        fitPicture(scene)
        drawTiles(scene, shownPart(scene, pixelScale, scene.layer.pictureTile))
        // blends with the tiles, so it is drawn with them: a group kept apart has none below
        drawGround(scene)
      }
      MapGroup.GROUND -> {
        drawWaterDepth(scene)
        drawBuildingShadows(scene)
        drawShapedLight(scene)
      }
      MapGroup.SHADE -> {
        drawCloudShadows(scene)
        drawSmog(scene)
      }
      MapGroup.LIGHTS -> {
        drawFlowLines(scene, pictures)
        drawAddedLights(scene)
        drawBounces(scene)
        // over the buildings and lamps, under the sprites
        drawPlumes(scene, shownPart(scene, pixelScale, 1))
      }
      MapGroup.PLANNED -> drawPreview(scene, pictures)
      MapGroup.MOVERS -> drawMovers(scene, pictures, shownPart(scene, pixelScale, UNITS_PER_TILE))
      MapGroup.SKY -> drawHighClouds(scene)
      MapGroup.MARKS -> {
        drawRoadSigns(scene)
        drawReach(scene, shownPart(scene, pixelScale, UNITS_PER_TILE))
        drawRoute(scene)
        drawNotes(scene, pictures)
      }
    }
  }
}

// draws in the pixels of the map, from the part of it that is shown
private fun DrawScope.inMapPixels(scene: MapScene, pixelScale: Float, draw: DrawScope.() -> Unit) {
  scale(pixelScale, pivot = Offset.Zero) {
    translate(-scene.originX.toFloat(), -scene.originY.toFloat(), draw)
  }
}

private fun DrawScope.drawPreview(scene: MapScene, pictures: MapPictures) {
  scene.preview?.let { drawPlanned(it, scene, pictures) }
}

private fun DrawScope.drawMovers(scene: MapScene, pictures: MapPictures, shown: IntRect) {
  scene.cars?.let { drawCars(it, scene.tileSize, scene.night, scene.roofedCars, scene.rowOffset) }
  if (scene.layer.showsTowers) {
    drawRotors(scene, pictures.rotors, pictures.sprites, shown)
  }
  drawPanelGlints(scene, pictures.plant)
  drawStageLights(scene)
  // every shadow lies under every sprite
  drawSpriteShadows(
    scene.sprites,
    pictures.sprites,
    scene.tileSize,
    scene.scaling,
    scene.spriteShadows,
    scene.glidePermille,
    scene.spritePoses,
  )
  drawSprites(
    scene.sprites,
    pictures.sprites,
    scene.tileSize,
    scene.scaling,
    scene.glidePermille,
    scene.spriteHeightScale,
    scene.calmZoomOut,
    scene.light,
    scene.tint,
    scene.smoothPixelArt,
    scene.spritePoses,
  )
}

// over the sprites and the clouds, under the reach and the route
private fun DrawScope.drawRoadSigns(scene: MapScene) {
  for (zone in scene.roadlessZones) {
    drawRoadSign(zone, scene.tileSize)
  }
}

// the shown part is in tiles
private fun DrawScope.drawPlumes(scene: MapScene, shown: IntRect) {
  if (scene.stillPlumes) {
    drawStillPlumes(
      scene.layer.city.tiles(),
      scene.tileSize,
      shown.left until shown.right,
      shown.top until shown.bottom,
      scene.rowOffset,
      scene.movingSmoke(),
    )
  }
}

// under the route; the shown part is in units of the map
private fun DrawScope.drawReach(scene: MapScene, shown: IntRect) {
  val reach = scene.reach
  if (reach.isEmpty()) return
  val tiles =
    IntRect(
      shown.left / UNITS_PER_TILE,
      shown.top / UNITS_PER_TILE,
      shown.right / UNITS_PER_TILE + 1,
      shown.bottom / UNITS_PER_TILE + 1,
    )
  drawReach(reach, scene.tileSize, scene.markColor, tiles)
}

// over the sprites and the clouds, under the chalk; without an open query card it costs nothing
private fun DrawScope.drawRoute(scene: MapScene) {
  val route = scene.route ?: return
  drawRoute(route, scene.tileSize, scene.markColor)
}

private fun DrawScope.drawNotes(scene: MapScene, pictures: MapPictures) {
  val isFine = scene.layer.atlas.tileSize > GraphicsSet.CLASSIC_TILE
  drawChalk(scene.chalk, scene.tileSize, rimmed = isFine)
  scene.cursor?.let { drawCursor(it, scene.tileSize) }
  if (scene.previewGlow) {
    scene.cursor?.let { drawPreviewGlow(it, scene.tileSize, scene.previewMillis) }
  }
  scene.cursor?.let { drawNeeds(it, scene, pictures) }
}

// inside the frame of the cursor, over its fill and glow
private fun DrawScope.drawNeeds(cursor: ToolMark, scene: MapScene, pictures: MapPictures) {
  val tile = scene.tileSize
  drawSiteSigns(cursor, tile) { at ->
    drawPixels(
      pictures.ghosts.of(TileConstants.LIGHTNINGBOLT.code).shownAt(onScreen(tile)).image,
      scene.scaling,
      dstOffset = IntOffset(at.x * tile, at.y * tile),
      dstSize = IntSize(tile, tile),
    )
  }
}

// the part of the map that the view shows, a tile [perTile] large
private fun DrawScope.shownPart(scene: MapScene, pixelScale: Float, perTile: Int): IntRect {
  val width = size.width / pixelScale
  val height = size.height / pixelScale
  val toPart = perTile.toFloat() / scene.tileSize
  return IntRect(
    floor(scene.originX * toPart).toInt(),
    floor(scene.originY * toPart).toInt(),
    ceil((scene.originX + width) * toPart).toInt(),
    ceil((scene.originY + height) * toPart).toInt(),
  )
}

// over the tiles, under the sprites
private fun DrawScope.drawGround(scene: MapScene) {
  if (scene.groundVariation) {
    drawGroundVariation(scene.layer, scene.tileSize)
  }
}

// over the ground, under the shadows
private fun DrawScope.drawWaterDepth(scene: MapScene) {
  if (scene.waterDepth) {
    drawWaterDepth(
      scene.layer.depthMask(),
      scene.layer.columns,
      scene.layer.rows,
      scene.tileSize,
      scene.glitterLevel,
      scene.glitterMillis,
    )
  }
}

// over the tiles, under the sprites; a city by night or without a raised tile costs nothing. The
// contact shadows draw the building shadows in their own pass, so that the two never add up
private fun DrawScope.drawBuildingShadows(scene: MapScene) {
  val shadows = scene.buildingShadows && scene.shadowLevel > 0f && scene.layer.heights.raised > 0
  if (scene.contactShadows) {
    drawContactShadows(
      scene.layer,
      scene.softBorders,
      scene.tileSize,
      if (shadows) scene.shadowLevel else 0f,
    )
  } else if (shadows) {
    drawBuildingShadows(scene.layer.heights, scene.tileSize, scene.shadowLevel)
  }
}

// a set without height pictures and a map without a raised tile cost nothing
private fun DrawScope.drawShapedLight(scene: MapScene) {
  val sun = scene.sunLight ?: return
  // an earthquake moves each row on its own, which the shapes do not follow
  if (scene.layer.heights.raised > 0 && !scene.isShaken) {
    drawShapedLight(scene.layer, scene.tileSize, sun)
  }
}

// over the shadows of the buildings, under the sprites; the shadow level is 0 at night
private fun DrawScope.drawCloudShadows(scene: MapScene) {
  if (scene.cloudShadows && scene.shadowLevel > 0f) {
    drawCloudShadows(
      scene.layer.columns,
      scene.layer.rows,
      scene.tileSize,
      scene.cloudMillis,
      scene.shadowLevel,
    )
  }
}

// over the sprites, under the cursor, the planned tiles and the chalk; a map seen from tiles of 16
// screen pixels up costs nothing
private fun DrawScope.drawHighClouds(scene: MapScene) {
  if (!scene.highClouds) {
    return
  }
  val strength = Altitude.strengthOf(onScreen(scene.tileSize).toFloat())
  if (strength > 0f) {
    val tile = scene.tileSize.toFloat()
    drawHighClouds(
      CloudSky(
        scene.layer.columns,
        scene.layer.rows,
        scene.tileSize,
        scene.cloudMillis,
        scene.shadowLevel,
        strength,
        scene.originX / tile,
        scene.originY / tile,
        scene.cursor?.area?.let { Offset(it.x + it.width / 2f, it.y + it.height / 2f) },
      )
    )
  }
}

// over the tiles, under the sprites
private fun DrawScope.drawSmog(scene: MapScene) {
  val smog = scene.smog ?: return
  val columns = scene.layer.columns
  val rows = scene.layer.rows
  if (scene.smogByShader) {
    drawSmogByShader(smog, columns, rows, scene.tileSize)
  } else {
    drawSmogPicture(smog, columns, rows, scene.tileSize)
  }
}

// over the haze, under the sprites; without the traffic map or a busy road it costs nothing
private fun DrawScope.drawFlowLines(scene: MapScene, pictures: MapPictures) {
  val flow = scene.flow ?: return
  pictures.flowLines.draw(this, flow, scene.tileSize.toFloat(), scene.flowPhase)
}

// an earthquake moves each row on its own, which the tile shader cannot
private val MapScene.isShaken: Boolean
  get() = rowOffset(0) != 0 || rowOffset(1) != 0

private val MapScene.isDrawnByShader: Boolean
  get() = tilesByShader && !isShaken

// the shader reads the full atlas at every zoom, so only the chunks need a picture of the size
private fun DrawScope.fitPicture(scene: MapScene) {
  if (!scene.isDrawnByShader) {
    scene.layer.fitTo(onScreen(scene.tileSize))
  }
}

// only the chunks in view, so that no other chunk is copied or reaches the GPU
private fun DrawScope.drawTiles(scene: MapScene, shown: IntRect) {
  val tile = scene.tileSize
  val pictured = scene.layer.pictureTile
  if (scene.isDrawnByShader) {
    drawTilesByShader(scene)
    return
  }
  if (!scene.isShaken) {
    scene.layer.forEachChunkIn(shown) { chunk, picture ->
      val area = chunk.area
      drawSeamless(
        picture,
        chunk.pictureOrigin,
        scene.scaling,
        srcOffset = IntOffset(area.left, area.top),
        srcSize = IntSize(area.width, area.height),
        dstOffset = IntOffset(area.left / pictured * tile, area.top / pictured * tile),
        dstSize = IntSize(area.width / pictured * tile, area.height / pictured * tile),
      )
    }
    return
  }
  // the shake moves a row by less than a tile, so a chunk beside the view may come into it
  val widened = IntRect(shown.left - pictured, shown.top, shown.right + pictured, shown.bottom)
  scene.layer.forEachChunkIn(widened) { chunk, picture ->
    val area = chunk.area
    for (row in area.top / pictured until area.bottom / pictured) {
      drawSeamless(
        picture,
        chunk.pictureOrigin,
        scene.scaling,
        srcOffset = IntOffset(area.left, row * pictured),
        srcSize = IntSize(area.width, pictured),
        dstOffset = IntOffset(area.left / pictured * tile + scene.rowOffset(row), row * tile),
        dstSize = IntSize(area.width / pictured * tile, tile),
      )
    }
  }
}

private fun DrawScope.drawPlanned(
  preview: PlannedTilesView,
  scene: MapScene,
  pictures: MapPictures,
) {
  val bounds = preview.bounds
  val tile = scene.tileSize
  for (y in bounds.y until bounds.y + bounds.height) {
    for (x in bounds.x until bounds.x + bounds.width) {
      val planned = preview.getTile(x, y)
      if (planned != CLEAR) {
        val left = x * tile + scene.rowOffset(y)
        val top = y * tile
        drawGhost(pictures.ghosts.of(planned).shownAt(onScreen(tile)).image, left, top, tile, scene)
        drawOpenSides(preview, x, y, left, top, tile, Color.Black)
        drawOpenSides(preview, x, y, left + 1, top + 1, tile - 2, Color.White)
      }
    }
  }
}

private fun DrawScope.drawGhost(
  image: ImageBitmap,
  left: Int,
  top: Int,
  tile: Int,
  scene: MapScene,
) {
  drawPixels(
    image,
    scene.scaling,
    dstOffset = IntOffset(left, top),
    dstSize = IntSize(tile, tile),
    colorFilter = GHOST,
  )
}

// a frame around the planned area, but none between two planned tiles
private fun DrawScope.drawOpenSides(
  preview: PlannedTilesView,
  x: Int,
  y: Int,
  left: Int,
  top: Int,
  size: Int,
  color: Color,
) {
  if (preview.getTile(x, y - 1) == CLEAR) fill(color, left, top, size, 1)
  if (preview.getTile(x, y + 1) == CLEAR) fill(color, left, top + size - 1, size, 1)
  if (preview.getTile(x - 1, y) == CLEAR) fill(color, left, top, 1, size)
  if (preview.getTile(x + 1, y) == CLEAR) fill(color, left + size - 1, top, 1, size)
}

/**
 * Where the [picture] of [sprite], drawn as [pose] says, lies on a map of tiles [tile] pixels
 * large: it covers as many tiles as it has pixels for, whatever its resolution.
 */
internal fun spriteArea(
  sprite: SpriteView,
  pose: SpritePose,
  picture: GamePicture,
  tile: Int,
): IntRect =
  IntRect(
    IntOffset(
      mapPixels(pose.x() + sprite.offx, tile),
      mapPixels(pose.y() + sprite.offy, tile),
    ),
    IntSize(
      picture.image.width * tile / picture.tileSize,
      picture.image.height * tile / picture.tileSize,
    ),
  )

/** [units] of a sprite in pixels of a map of tiles [tile] pixels large. */
internal fun mapPixels(units: Int, tile: Int): Int = units * tile / UNITS_PER_TILE

// a place between two units is kept until it is a pixel, so that zoomed in it moves finely
internal fun mapPixels(units: Float, tile: Int): Int = (units * tile / UNITS_PER_TILE).toInt()

/** Draws with [degrees] of turn clockwise around the middle of [area]. */
internal fun DrawScope.turned(degrees: Float, area: IntRect, draw: DrawScope.() -> Unit) {
  if (degrees == 0f) {
    draw()
    return
  }
  val middle = Offset(area.left + area.width / 2f, area.top + area.height / 2f)
  rotate(degrees, middle, draw)
}

/** Draws the visible [sprites] on a map of tiles [tile] pixels large. */
internal fun DrawScope.drawSprites(
  sprites: Array<SpriteView>,
  images: SpriteImages,
  tile: Int,
  scaling: MapScaling,
  glidePermille: Int = 1000,
  heightScale: Boolean = false,
  calmZoomOut: Boolean = false,
  light: LightMix? = null,
  tint: TileTint = TileTints.none(),
  smoothPixelArt: Boolean = false,
  poses: SpritePoses = SpritePoses(SpritePoses::straight),
) {
  for (sprite in sprites) {
    if (!sprite.isVisible) continue
    val pose = poses.poseOf(sprite, glidePermille)
    val frame = pose.frame() - 1
    val image = images.frame(sprite.kind, frame) ?: continue
    val area = spriteArea(sprite, pose, image, tile)
    val scale = if (heightScale) SpriteAltitude.scaleOf(pose.altitude()) else 1f
    val turn = pose.turnDegrees()
    val onScreen = onScreen(tile)
    // a classic picture that shrinks is averaged by the mipmaps of the GPU, as the tile shader
    // does; a finer one has an averaged copy of the size on the screen
    val averaged = calmZoomOut && !image.isAveraged && ZoomOutSampling.samplesPerAxis(onScreen) > 1
    val grown = grownAround(area, scale)
    // the GPU scales a picture that is not drawn plain by linear filtering; no scaled copy is made
    val quality =
      when {
        averaged -> FilterQuality.Medium
        scale != 1f || turn != 0f -> FilterQuality.Low
        else -> null
      }
    // zoomed in, a shader of its own upscales the picture, as the tile shader does the tiles
    val draw: DrawScope.(GamePicture, Float) -> Unit =
      if (smoothPixelArt && UpscaleChoice.isUpscaledAt(onScreen, image.tileSize)) {
        { picture, alpha -> drawUpscaled(picture.image, grown.topLeft, grown.size, alpha) }
      } else {
        { picture, alpha ->
          drawSpriteImage(picture.shownAt(onScreen).image, grown, scaling, quality, alpha)
        }
      }
    // the tints of the tile atlas: those of the phases of the day light, else the one of the map
    val from = if (light == null) tint else DayLight.tintOf(light.from())
    turned(turn, grown) {
      draw(images.frame(sprite.kind, frame, from) ?: image, 1f)
      if (light != null && light.toPermille() > 0) {
        // the light of the next phase over that of the last, as the shader mixes the two atlases
        val to = images.frame(sprite.kind, frame, DayLight.tintOf(light.to())) ?: image
        draw(to, light.toPermille() / PERMILLE)
      }
    }
  }
}

// [quality] is none for a picture that is drawn plain, pixel by pixel
private fun DrawScope.drawSpriteImage(
  image: ImageBitmap,
  area: IntRect,
  scaling: MapScaling,
  quality: FilterQuality?,
  alpha: Float,
) {
  if (quality == null) {
    drawPixels(image, scaling, dstOffset = area.topLeft, dstSize = area.size, alpha = alpha)
    return
  }
  drawImage(
    image,
    IntOffset.Zero,
    IntSize(image.width, image.height),
    area.topLeft,
    area.size,
    alpha = alpha,
    filterQuality = quality,
  )
}

/** [area] scaled by [scale] around its middle. */
internal fun grownAround(area: IntRect, scale: Float): IntRect {
  val width = Math.round(area.width * scale)
  val height = Math.round(area.height * scale)
  val left = area.left + (area.width - width) / 2
  val top = area.top + (area.height - height) / 2
  return IntRect(left, top, left + width, top + height)
}

/**
 * The frame of the cursor, black, white and in the color of the tool, as the original game drew it,
 * the fill of the tool over its tiles and a cross on each tile the tool cannot build on.
 */
private fun DrawScope.drawCursor(cursor: ToolMark, tile: Int) {
  val area = cursor.area
  val x0 = area.x * tile
  val x1 = (area.x + area.width) * tile
  val y0 = area.y * tile
  val y1 = (area.y + area.height) * tile
  fill(Color.Black, x0 - 1, y0 - 1, x1 - (x0 - 1), 1)
  fill(Color.Black, x0 - 1, y0, 1, y1 - y0)
  fill(Color.Black, x0 - 3, y1 + 3, x1 + 4 - (x0 - 3), 1)
  fill(Color.Black, x1 + 3, y0 - 3, 1, y1 + 3 - (y0 - 3))
  fill(Color.White, x0 - 4, y0 - 4, x1 + 4 - (x0 - 4), 1)
  fill(Color.White, x0 - 4, y0 - 3, 1, y1 + 4 - (y0 - 3))
  fill(Color.White, x0 - 1, y1, x1 + 1 - (x0 - 1), 1)
  fill(Color.White, x1, y0 - 1, 1, y1 - (y0 - 1))
  val border = Color(cursor.colors.border)
  fill(border, x0 - 3, y0 - 3, x1 + 1 - (x0 - 3), 2)
  fill(border, x1 + 1, y0 - 3, 2, y1 + 1 - (y0 - 3))
  fill(border, x0 - 1, y1 + 1, x1 + 3 - (x0 - 1), 2)
  fill(border, x0 - 3, y0 - 1, 2, y1 + 3 - (y0 - 1))
  fill(Color(cursor.colors.fill), x0, y0, x1 - x0, y1 - y0)
  for (blocked in cursor.blocked) {
    cross(blocked, tile)
  }
}

// a cross that says "not here" by its shape, not by its color alone
private fun DrawScope.cross(at: CityLocation, tile: Int) {
  val left = (at.x * tile + 2).toFloat()
  val top = (at.y * tile + 2).toFloat()
  val right = (at.x * tile + tile - 3).toFloat()
  val bottom = (at.y * tile + tile - 3).toFloat()
  for ((color, width) in listOf(Color.Black to OUTER_LINE, Color.White to INNER_LINE)) {
    val paint =
      Paint().apply {
        this.color = color
        strokeWidth = width
        strokeCap = StrokeCap.Square
        isAntiAlias = false
      }
    drawIntoCanvas {
      it.drawLine(Offset(left, top), Offset(right, bottom), paint)
      it.drawLine(Offset(left, bottom), Offset(right, top), paint)
    }
  }
}

private fun DrawScope.fill(color: Color, left: Int, top: Int, width: Int, height: Int) {
  drawRect(
    color,
    topLeft = Offset(left.toFloat(), top.toFloat()),
    size = Size(width.toFloat(), height.toFloat()),
  )
}

// over the night lights and the mirror, under the sprites; a map without a bounce costs nothing
private fun DrawScope.drawBounces(scene: MapScene) {
  val bounces = scene.bounces ?: return
  // before a bounce scales the tiles, or the picture would change its size back and forth
  fitPicture(scene)
  bounces.forEachBounce { x, y, width, height, scale ->
    drawBounce(scene, IntRect(x, y, x + width, y + height), scale)
  }
}

// the tiles of the area once more, scaled around its middle and clipped to the scaled area, so that
// the map below stays as it is
private fun DrawScope.drawBounce(scene: MapScene, area: IntRect, scale: Float) {
  val tile = scene.tileSize
  val pivot = Offset((area.left + area.right) * tile / 2f, (area.top + area.bottom) * tile / 2f)
  val halfWidth = area.width * tile * scale / 2
  val halfHeight = area.height * tile * scale / 2
  val pictured = scene.layer.pictureTile
  clipRect(pivot.x - halfWidth, pivot.y - halfHeight, pivot.x + halfWidth, pivot.y + halfHeight) {
    scale(scale, pivot) {
      drawTiles(
        scene,
        IntRect(
          area.left * pictured,
          area.top * pictured,
          area.right * pictured,
          area.bottom * pictured,
        ),
      )
    }
  }
}
