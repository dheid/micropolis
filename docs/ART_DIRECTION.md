# Art direction of the modern mode

How the pictures of the modern mode look, so that all of them belong to one game. Read it before drawing or reviewing a
picture for `game-images/modern/`. How a picture is drawn, and the style of the classic mode, are in
[DRAWING.md](DRAWING.md); the rules for the look of both modes are in [GAME_DESIGN.md](GAME_DESIGN.md#rules).

**In one sentence**: a tidy model town in the afternoon sun – the projection of the original, twice its resolution, calm
natural ground, and strong color only where the player has to look.

![Samples of the modern set above the same map with the classic pictures](images/art-direction-map.png)

## Perspective

**The projection of the original stays.** Tiles are squares seen from straight above. A roof is the undistorted ground plan
of its building, and the walls run to the lower left at 45 degrees, so that the left and the front wall show the height.
There is no vanishing point.

The reason is the renderer: no picture can overlap the tile behind it, and this projection shows height inside the lot.
It also keeps a map readable that mixes modern pictures with classic ones while the set is incomplete. Roads, rails and
sprites are seen from straight above, without a wall. Only the tornado stands upright.

## Tile size

**32 pixels per tile**, for tiles and for sprites.

- 32 is the largest zoom level (`ZoomLevels`), so the closest view shows every pixel as it was drawn, and 16 and 8 are
  exact halves and quarters.
- 16 pixels leave no room for what sets the modern look apart: a window of 2 × 3 pixels, a pitched roof, a curb.
- 64 pixels would mean four times the pixels to draw and to keep in memory, and no zoom level shows them at a normal
  display scale.

A picture is drawn at 32 pixels, never enlarged from 16. The renderer needs
[#230](https://github.com/dheid/micropolis/issues/230) for tiles of this size. A sprite is still placed by the size of its
picture (`drawSprites` in `MapDrawing.kt`), so sprites with twice the pixels need a change there first.

## Palette

**34 colors in ramps, and no others.** A ramp has a lit, a normal and a dark tone. A pixel is opaque or empty: no
gradient, no anti-aliasing, no pattern of two colors for a tone in between, because the shaders add light, blur and
smooth edges themselves.

|          Role           |            Lit, normal, dark            |                                  Used for                                   |
|-------------------------|-----------------------------------------|-----------------------------------------------------------------------------|
| Land                    | `EARTH` `#d6ba90` `#c8a87c` `#a88860`   | bare ground and its shadow, the ridge of a pitched roof                     |
| Shore                   | `SAND` `#e6d5a8`                        | the beach between land and water                                            |
| Lawn                    | `GRASS` `#93b45e` `#7da04f` `#5e8242`   | ground of residential zones, parks and public buildings                     |
| Trees                   | `LEAF` `#6c9646` `#47743a` `#2b4f30`    | woods, single trees, hedges                                                 |
| Water                   | `WATER` `#7cb2dc` `#4a8cc0` `#3a78ac`   | shallows and waves, open water, the dark side of a wave                     |
| Stone                   | `STONE` `#cac3b5` `#a7a196` `#7b776f`   | walls, flat roofs, curbs, footpaths, ground of commerce                     |
| Roads and industry yard | `ASPHALT` `#6f7176` `#56585e` `#3c3e44` | yard of industry, asphalt, its edge in the shade                            |
| Deepest tone            | `INK` `#23252b`                         | gaps, openings, the plate of the power bolt; never a line around everything |
| Residential             | `BRICK` `#d08260` `#b45e44` `#823f32`   | tiled roofs, brick walls, the plate of the letter R                         |
| Commercial              | `GLASS` `#a4c2c4` `#5f878e` `#38545c`   | curtain walls, windows, the plate of the letter C                           |
| Industrial              | `OCHRE` `#dcae4a` `#b98a36` `#7f5f2c`   | halls, the striped fence                                                    |
| Light                   | `WHITE` `#f6f3ea`, `LAMP` `#ffe9a0`     | road markings, zone letters; panes that catch the sun                       |
| Power and danger        | `FLAME` `#ffdc20` `#ff961e` `#f0401c`   | the power bolt, fire, explosions, warning lights                            |

Bare land is the most frequent color of the map, so it is the calmest. Full saturation is reserved for `FLAME`, so that
danger and missing power stand out in any city.

### Colors the map effects read

The shaders recognize things by the color of a pixel. A picture that breaks one of these rules glows, glitters or
ripples in the wrong place:

|                                                              Rule                                                               |                                     Reason                                     |
|---------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------|
| Only water is blue: in no other color is blue more than 25 above red and green. Glass is a grayish green, therefore.            | `wetPixel` in `TileShader.kt` finds the shore by it, and the shimmer the waves |
| On a building only `WHITE`, `LAMP` and `FLAME` have a brightness of 200 or more; a sunlit wall ends at `STONE` `#cac3b5` (195). | `NightTint.LIGHT_LUMINANCE`: brighter pixels are the lit windows of the night  |
| Only flames have a red of 240 or more with a blue of 32 or less.                                                                | `NightTint` lets them burn on at night                                         |
| Solar panels are the one exception to the first rule: their blue is at least 90 above red.                                      | `PANEL_GLINTS` moves the glint of the sun over them                            |

![The samples at night: only panes and letters shine](images/art-direction-night.png)

## Light and shadow

- **The sun stands at the upper left**, as in the original and in `BuildingShadow` (`SUN_X`, `SUN_Y`). The left wall is
  lit, the front wall is one tone darker, roofs have a light edge at the top and left and a dark one at the right.
- **The picture holds the short shadow of its own lot**: to the lower right, 3 pixels plus a fifth of the height, one step
  down the ramp of the ground it falls on. It never leaves the lot.
- **The effects add the rest**, and a picture must not paint it: long shadows onto neighbors (`BUILDING_SHADOWS`), the soft
  shade at the foot of buildings and shores (`CONTACT_SHADOWS`), the shadow of aircraft (`SPRITE_SHADOWS`, #1097), night
  and time of day (`NIGHT_LOOK`, #1096, and `DAY_LIGHT`), and the bloom of bright pixels (`GLOW`, #1102).
- **Night is prepared by day**: about one window in four is painted in `LAMP`. By day it reads as a pane in the sun, at
  night it is a lit window. A picture without such panes is a dead building at night.
- All effects can be off, on a computer without a GPU too. A picture has to be complete without them.

## Level of detail

- **The smallest detail is 2 pixels**, because one pixel vanishes at the zoom level 16. Lines of one pixel are for
  edges, joints and highlights whose loss changes nothing.
- One scale for everything: a window has 2 × 3 pixels (3 × 3 in a house), a storey 5, a tree 9 to 17, a footpath 4 to 5,
  a road 24 with a curb of 2 on each side. The lanes stay where `RoadLanes` lets the cars drive.
- **Zone heights**: houses 9 to 10 pixels, middle density about 17, high density 30 to 42.
- A lot has one main building with one mark that tells what it is, and at most five kinds of details. Calm areas are part
  of the picture. The rules of [DRAWING.md](DRAWING.md#ground-border-and-details) for lots hold here too: no roads, rails, cars
  or trains on a lot, no tree on a wall, nothing that overlaps by accident.
- Ground tiles repeat hundreds of times, so they carry two to four quiet marks and nothing the eye could find again.
- Edges fit every neighbor: a shore, wood or road piece is made by one function from its open sides.

## Animation

- **What moves**: water, smoke, fire, the fountain, the radar, cars, rotors – things that move in reality. Buildings, ground
  and letters stand still.
- **Loops of the tiles** keep the number of frames of the classic file, because `tiles.rc` addresses them. The map shows one
  frame per tick, which is 8 frames a second at normal speed (`Speed.NORMAL`, 125 ms) and up to 40 at fast speeds.
  A loop has to look calm at both, so neighboring frames differ in few pixels and the loop closes without a jump.
- **Nothing flashes more than three times a second**; the power bolt blinks once a second (`ZoneBlinker`).
- Motion a shader does better is left to it: swaying trees, shimmering water, drifting smoke, turning blades. The picture
  is then a good still image, which is also what a player with reduced motion sees.
- What moves is a transparent layer of its own over a still picture, so that the building exists only once.

## Readability

A picture is accepted only if zone type, power and density can be told apart **without color**, at 32, 16 and 8 screen
pixels per tile and in gray. Each has two marks that do not depend on color, one large for the far view and one small for the
near one:

|             |                                 From afar (8 pixels)                                 |                     From near                      |
|-------------|--------------------------------------------------------------------------------------|----------------------------------------------------|
| Residential | medium gray ground with a dark, dotted border: lawn and hedge                        | pitched or flat roofs, trees, the letter R         |
| Commercial  | the lightest ground, without a border: paving to the edge                            | glass walls, awnings, the letter C                 |
| Industrial  | the darkest ground with a border of light and dark stripes: yard and fence           | saw-tooth roof, chimneys, tanks, the letter I      |
| Density     | how much of the lot is built on: several small roofs, one block, towers that fill it | storeys, counted in rows of windows                |
| No power    | a dark square with a light bolt over the center tile, blinking                       | the same; windows stay dark (`DARK_WITHOUT_POWER`) |

- An empty zone shows the ground, the border and the letter of its kind.
- The letter is `WHITE` on a dark plate, 9 rows of 2 pixels high, so that it is still a mark at 8 pixels per tile. It sits
  on a roof and may be anywhere on the lot.
- Brightness carries meaning: the grounds of the three zones differ by at least 25 of 255 in gray (commerce 195,
  homes 140, industry 112).
- Meaningful marks have a contrast of at least 3:1 to what surrounds them
  ([accessibility rules](UI_GUIDELINES.md#accessibility-rules)).

![The samples and their classic counterparts at 32, 16 and 8 pixels per tile, in color and in gray](images/art-direction-zoom.png)

Terrain, roads and sprites pass the same test: water, land, wood and asphalt differ in brightness or texture.

![The samples and the classic pictures in gray](images/art-direction-gray.png)

The middle and the high density are the closest pair: at 8 pixels in gray they differ only by how far the building
fills the lot. Compare these two first when drawing a series.

## How pictures are made

**A program draws them, layer by layer**, as [DRAWING.md](DRAWING.md) describes and as the maintainer approved it for the
buildings of milestone 33. The samples on this page were made the same way.

|               Way               |                                                            Cost                                                            |                                                Result                                                 |
|---------------------------------|----------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------|
| **Drawn by a program** (chosen) | working time only; a change is a changed line                                                                              | one projection, light and palette by construction; variants and matching edges come from one function |
| Commissioned artist             | a fee for all tile sheets, sprites and icons ([list](DRAWING.md#what-has-to-be-drawn)), and a contract that allows GPL-3.0 | the most personal style; every later building needs the artist again                                  |
| Image model                     | little per picture, much for corrections                                                                                   | tried on 2026-12-22 and not usable ([why](DRAWING.md#what-did-not-work-image-models))                 |

**License**: every picture is an original work under GPL-3.0 or comes with a license compatible with it. Nothing is taken or
traced from another game. Each file gets a row with author, license and origin in `game-images/modern/SOURCES.md`, which
[#1132](https://github.com/dheid/micropolis/issues/1132) creates together with the test that checks it.

## Before a picture is accepted

1. It uses only the palette, and the color rules of the map effects hold.
2. It stands on a map picture beside its neighbors and beside the classic picture: at 32, 16 and 8 pixels per tile,
   in color and in gray.
3. It was seen with the night look, and with all effects off.
4. Its edges fit every neighbor in a map picture of all combinations.
5. The maintainer has seen that comparison in the pull request.

