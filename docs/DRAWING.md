# Drawing the pictures of the game

How to draw new tiles, buildings and icons so that they look like those of the original, and what a completely new set
of graphics has to deliver. Read it before drawing or changing a picture. The style of the buildings drawn this way was
approved by the maintainer on 2026-12-22 (milestone 33).

Pictures are **drawn by a program, layer by layer**, as the artists of 1989 did with a paint program: first the ground,
then paths, the shadow, the block, its windows and roof, last the details. The program is the source of the picture, so
a change is a changed line instead of a repainted file, and all buildings share angle, light and palette.

![The museum layer by layer: ground, paths, block with shadow, columns and roof, details](images/drawing-layers.png)

- [`tools/pixel_art.py`](../tools/pixel_art.py): palette, `Canvas` (ground, box, shadow, roof edge, tree, car, frame)
  and `tool_icons`
- [`tools/draw_buildings.py`](../tools/draw_buildings.py): one function per building, `museum()` is a good model
- [`tools/draw_wide_roads.py`](../tools/draw_wide_roads.py): the tiles, cars and icons of the wide road, made from the
  ways of each road shape
- [`tools/draw_wood_ends.py`](../tools/draw_wood_ends.py): the classic picture of the narrow ends of woods, put together
  from the forest edges of `terrain.png`

```bash
uv run python tools/draw_buildings.py --preview build/drawing museum   # beside the originals, and layer by layer
uv run python tools/draw_buildings.py museum                           # writes the tiles and the three icons
uv run python tools/draw_buildings.py --check                          # whether the committed pictures are those of the program
```

## The style of the original

Measured on the files in `micropolis-foundation/src/main/resources/game-images/`.

### Palette

All tiles together use exactly these 14 colors, the sprites 12 of them. Nothing is blended: no gradient, no
anti-aliasing, a pixel is opaque or empty. A tone in between is a pattern of two colors.

|   Name   |   Color   |                              Used for                              |
|----------|-----------|--------------------------------------------------------------------|
| `BLACK`  | `#000000` | gaps, windows in dark walls, the right edge of a roof              |
| `DARK`   | `#3f3f3f` | walls in the shade, asphalt, dark roofs                            |
| `GRAY`   | `#7f7f7f` | roofs, paths, parking lots                                         |
| `LIGHT`  | `#bfbfbf` | lit walls, light roofs, concrete                                   |
| `WHITE`  | `#ffffff` | the brightest walls, roof edges, highlights, road markings         |
| `EARTH`  | `#cc7f66` | bare ground, the most frequent color of all                        |
| `TAN`    | `#997f4c` | the shadow on earth, wood, sleepers of rails, shores               |
| `GRASS`  | `#00e600` | lawn, the lit side of trees; border of residential zones           |
| `FOREST` | `#007f00` | the shadow on grass, the dark side of trees; border of green sites |
| `SKY`    | `#6666e6` | water, glass in the light; border of commerce, police and seaport  |
| `BLUE`   | `#0000e6` | waves, glass in the shade, blue walls                              |
| `RED`    | `#ff0000` | walls and accents; border of the fire station                      |
| `YELLOW` | `#ffff00` | lights, flashes; border of industry, power plants and airport      |
| `ORANGE` | `#ff7f00` | small accents only, the rarest color; the monster                  |

### Projection and light

- **Roofs are plans**: a roof is the ground plan of the building without any distortion, a circle stays a circle.
- **Height runs to the lower left at 45 degrees**: a building of height *h* shows its left and its front wall, both
  shifted *h* pixels to the left and *h* pixels down. A round tower is a tube in this direction. There is no vanishing
  point and no other angle, because everything on the map shares this one.
- **Light comes from the left**: the left wall is the lighter one, the front wall the darker one or full of dark
  windows. The roof has a light edge above, left and below and a black one on the right.
- **The shadow falls to the lower right**, about 3 pixels wide for a building of 10 pixels height: `TAN` on earth,
  `FOREST` on grass. It is part of the picture; the modern mode adds the long shadows itself,
  from [the height pictures](ART_DIRECTION.md#the-height-pictures).
- Heights that look right on 48 pixels: a shed 3 to 5, a normal building 8 to 11, a tower 13 and more. The height has to
  fit below and left of the roof, so a tall building has its roof at the upper right.
- Seen from above, lines keep to one direction: rows of windows follow the wall, so they are slanted at 45 degrees too.

### Ground, border and details

- The ground is `EARTH` with a few single pixels of `TAN`, `FOREST` and `GRASS`, or `GRASS` with single `FOREST` pixels
  (about 25 on 48 × 48). Poor zones and industry stand on earth, rich zones and public buildings on grass.
- A border of one pixel in the color of the kind (see the palette) closes the lot. In the classic zones a roof may cut
  through it, and hospital and church have a black one.
- A lot of the original has a gray path, drive or parking lot that reaches the border, and a few living details: two to
  four trees at the corners, cars of 2 × 3 pixels in different colors, a flag, a bolt.
- A new building shows **no roads, rails, cars or trains** on its lot, because the player lays real ones beside it and the picture
  then looks doubled (maintainer decision of 2026-12-22). Lawns with trees, benches and flowers take their
  place, with a footpath to the door. A gray `square` soon reads as a parking lot, so at most a formal building like the
  city hall has one. Only the icon of the station shows rails and a train.
- An entrance tells what the building is: columns and banners at the museum, a coat of arms and wide stairs at the city
  hall. Things that belong together are connected: the cable of the solar plant runs from the mast to the batteries.
- Single stray pixels on the ground look like mistakes on earth; `specks` are for grass only.
- Nothing overlaps by accident: no tree on a wall, no panel under a house (maintainer, 2026-12-22). A wall reaches as far
  to the left of its roof as it is high, so check the lower left corner enlarged.
- What stands upright on a roof leans too: the pole of a flag rises to the upper right at 45 degrees like the edges of the
  walls (maintainer, 2026-12-22).
- Water has one tone (`SKY`) with a few short `BLUE` waves. A light and a dark side make a dome of a pond, and rings in it
  a pan (maintainer, 2026-12-22: the first fountain of the large park).
- Leave calm areas. A lot of 48 × 48 pixels bears one main building with one mark that tells what it is (dome, columns,
  clock, panels) and at most five kinds of details. The mark must be visible at half the size and in gray.
- Zone centers carry the letter R, C or I as part of the roof.

### The other pictures

- **Terrain** (`terrain.png`): water is `SKY` with single `BLUE` pixels, the shore a ragged line of `TAN`; forest is a
  dense noise of `GRASS` and `FOREST` that frays out at its edges, with a little `TAN` below as its shadow.
- **Roads, rails, power lines**: seen from straight above. Asphalt is `DARK` with white center lines and black shoulders,
  a crossing has a small traffic light. Rails are two `GRAY` lines on `TAN` sleepers with black gaps, power lines two
  dark lines with a mast and its `TAN` shadow.
- **Cars** (`traffic.png`, `wide_traffic.png`): transparent layers over the road, a few pixels each, light body, white front, black shadow.
- **Sprites**: seen from straight above without a wall, transparent background, `LIGHT` and `WHITE` bodies with a dark
  edge at the lower side. Only the tornado stands upright.

## Drawing a new building

1. Look at two or three originals of the same kind enlarged (`--preview` shows six) and write down in one sentence what
   makes the building recognizable.
2. Write a function in `tools/draw_buildings.py` that returns a `Canvas`, and add it to `BUILDINGS` with the border
   colors and the ground of its icon. `ground` and `specks` stay parameters, because the icon is drawn without them.
   Give the canvas a seed of its own, so that the specks differ from those of the neighbors.
3. Draw in this order and call `step()` after each layer: paths, main block (`box` draws the shadow first), windows and
   roof, smaller blocks in front, details. Later layers cover earlier ones, so work from the back (upper right) to the
   front (lower left).
4. Buildings of 4 × 4 or 6 × 6 tiles pass `tiles=`; a building of one tile is written as text (`WIND_TOWER`, the five
   of `tools/landmarks.py`), because there each pixel counts. A figure never raises an arm (maintainer, 2026-12-24),
   because at this size it looks like a salute.
5. Compare with `--preview`: the row of originals above, the new ones, gray, and half size. Ask: same angle? same light?
   as calm as the originals? recognizable in gray and at half size? told apart from its neighbors?
6. Show the maintainer the comparison before anything is built on it. Then write the files and follow
   [EXTENDING.md](EXTENDING.md#add-a-building-of-the-modern-mode), with a row per file in
   [`SOURCES.md`](../micropolis-foundation/src/main/resources/game-images/SOURCES.md).

![Above originals, below the buildings of milestone 33, then in gray and at half size](images/drawing-compare.png)

**Icons.** `tool_icons` makes all three from one picture of 24 × 24 pixels: the unselected one on a checkerboard, the
selected one on its ground and the flat one. Icons of three-tile buildings take every second pixel of the building
(`half`), which keeps hard edges and the palette; averaging blurs them. If that is unclear, draw the symbol anew, as
`wind_symbol` does: large shapes with a black outline of one pixel. `SYMBOLS` names the icons that show
something else than their building, as the rails of the station. `FlatToolIconsTest` fails if two by two pixels of a
symbol happen to alternate between black and white; change one of them.

**Animation.** A frame changes few pixels and keeps the rest identical. Draw what moves as its own transparent layer
(`sprites/rotor.png` over `tiles/wind_tower.png`, which the map turns by itself, the smoke of `coal_smoke_frames.png` over `coal.png`), so that the building
exists only once.

## A completely new set of graphics

The modern mode has pictures of its own for everything in `game-images/modern/`, 32 pixels per tile. They are drawn with
pxl in [`tools/art/`](../tools/art/); perspective, colors and tool chain are in [ART_DIRECTION.md](ART_DIRECTION.md). The
pictures of 16 pixels in `game-images/` are the classic set, and the Python programs above draw those of them that are
not from the original.

### What has to be drawn

`GraphicsSet.modern()` takes a file from `game-images/modern/<tiles|sprites|icons>/` and the classic one while it is
missing, so another set can be delivered file by file. A file keeps the name and the layout of its classic file, because
`graphics/tiles.rc` addresses the cells by position, and `graphics/drawn_tiles.rc` those of the tiles that only maps draw.

A set says in `GraphicsSet.tileSize` how many pixels its pictures have for a tile, 16 or 32; at 32 every tile sheet and
every sprite (the blades of `rotor.png` too) is exactly twice as wide and high as the classic one. A sprite covers the
same part of the map in both. A classic picture that stands in is enlarged without smoothing. The map averages a set of
32 pixels where the screen shows fewer, so a line of one pixel gets paler when the player zooms out but does not break.
The sizes below are those of the classic files.

|                                                 Group                                                  |                                                                        Content                                                                        |
|--------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------|
| `terrain.png`, 16 × 1024                                                                               | earth, 3 kinds of water, 16 shores, 17 forest and forest edges, 4 woods, 4 rubble, 4 flood, 4 radiation, 8 frames of fire                             |
| `wood_ends.png`, 16 × 224                                                                              | 7 narrow ends of woods in 2 variants, shown by the modern mode only                                                                                   |
| `roads.png`, `rails.png`, `wires.png`, 16 × 256 each; `roadwire.png`                                   | straight pieces, curves, junctions, crossings, bridges                                                                                                |
| `traffic.png`, 128 × 256                                                                               | cars as transparent layers, light and heavy traffic, each moving in frames                                                                            |
| `wide_traffic.png`, 128 × 112                                                                          | the same for the wide road, whose cars drive farther from the middle; a row for each way, the last for the crossing                                   |
| `res_zones.png` (19 lots), `com_zones.png` (21), `ind_zones.png` (9), 48 × 48 per lot                  | the empty zone first, then density and land value; the last two of `res_zones` are hospital and church                                                |
| `res_houses.png`, 16 × 192                                                                             | 12 single houses                                                                                                                                      |
| `police`, `firestation` (48), `coal`, `nuclear`, `seaport`, `stadium`, `stadium2` (64), `airport` (96) | public buildings; `stadium2` is the stadium during a game                                                                                             |
| `misc_animation.png`, 16 × 2128                                                                        | 133 cells: power-out flash, radar 8, fountain 4, factory 8, explosion 8, football game, open bridges, reactor 4 and others                            |
| `*_smoke_frames.png`                                                                                   | transparent smoke of the coal plant and of four factories, 4 frames each                                                                              |
| 61 sprites                                                                                             | train 5, helicopter 8 directions, airplane 11 (8 directions and 3 small ones of start and landing), ship 8, monster 16, tornado 3, explosion 6, bus 4 |
| 78 icons                                                                                               | the tools in three versions each (`ic*.png`)                                                                                                          |

The numbers come from `tiles.rc` and `SpriteKind`; look there before drawing, because a comment tells what each cell is.

### How to go about it

1. **Settle the grid first**: tile size, projection, direction of the light, palette by role, size of a window, a door, a
   car and a tree ([ART_DIRECTION.md](ART_DIRECTION.md)). They are functions and constants of the kit, and nothing outside
   it states a color or an angle. Draw anew at the new size, do not enlarge.
2. **One sample per group before any series**: a shore, a crossing, a residential zone at three densities, one public
   building, one sprite, one icon, together on one map picture. Approve that, then draw the rest.
3. **Keep height inside the lot**, because no picture can overlap the tile behind it.
4. **Generate variants, do not draw them**: the 16 shores, forest edges, road and rail pieces come from one function with
   the open sides as parameter. Edges must match every neighbor, so check them in a map picture of all combinations
   and not one by one. Ground and shadow colors match across all files.
5. **Densities as a series**: the same function with more height, more windows and richer ground, so a zone visibly
   grows. Keep a mark that does not rely on color.
6. **Sprites**: one solid model per vehicle, drawn anew for each heading (`solid()`), because turning
   pixel art by 45 degrees tears its lines. The light stays at the left for all directions.
7. **Order**: terrain, roads and rails, power lines, zones, public buildings, animations, sprites, icons. Each builds on
   the colors of the ones before.
8. **Judge on the map**: a built city at 8, 16 and 32 screen pixels per tile, by day and night, in gray, beside the
   classic one. A single lot enlarged always looks better than it plays.

## What did not work: image models

On 2026-12-22 the six buildings of milestone 33 were first generated with Stable Diffusion XL on a local GPU (16 GB). None
of the pictures was usable; the maintainer's verdict was that they did not fit the original even remotely. Do not repeat
these attempts without a new reason, such as a model trained on this projection.

Common to all: `stabilityai/stable-diffusion-xl-base-1.0` with the VAE `madebyollin/sdxl-vae-fp16-fix`, 1024 × 1024
pixels, 28 steps (36 with a sketch), guidance 6.5 to 7.5, six to eight seeds per building; then averaged down to 46 × 46,
sharpened, each pixel set to the nearest color of the palette, and framed.

|                                       Attempt                                        |                                                    Result                                                    |
|--------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------|
| Text prompt with the LoRA `nerijs/pixel-art-xl` ("1989 city builder, EGA palette …") | houses of a fantasy village; no solar power plant among them; "pixels" of uneven size that match no grid     |
| Text prompt without a LoRA ("flat vector illustration, bird's eye view …")           | recognizable buildings in good colors, but isometric or frontal, and a blur after the reduction to 48 pixels |
| Own sketch in the right projection as input (image to image, strength 0.35 to 0.62)  | weak: hardly more than the sketch; strong: the walls turn into frontal facades and the 45 degrees are lost   |

Why it failed, which holds for other image models too:

- **The projection is unusual.** An undistorted roof with walls to the lower left occurs in hardly any training picture, so
  the model drifts to isometric or frontal views, whatever the prompt says.
- **The grid is too coarse.** 48 × 48 pixels leave about 2300 deliberate decisions. A model draws a thousand times as much
  detail around the building, and averaging turns it into noise; a line of one pixel does not survive.
- **Consistency cannot be prompted.** The same seed or all buildings on one sheet bring the colors closer together, but
  neither the angle nor the light nor the size of windows and trees.
- **Correcting costs more than drawing.** A generated picture cannot be changed in one place, a line of the program can.

An image model may still serve for ideas, for example which features make a building recognizable. If one is ever used
for a picture that ships, `SOURCES.md` names the model and its license.
