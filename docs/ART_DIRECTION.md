# Art direction of the modern mode

How the pictures of the modern mode look, so that all of them belong to one game. Read it before drawing or reviewing a
modern picture. The style of the classic mode is in [DRAWING.md](DRAWING.md); the rules for the look of both modes are in
[GAME_DESIGN.md](GAME_DESIGN.md#rules). How the same toy city sounds is in [SOUND_DIRECTION.md](SOUND_DIRECTION.md).

**In one sentence**: a cheerful toy city of 2026 in the sun – seen from above with the fronts of its houses, full of small
jokes, and readable at a glance.

![The same city with the classic pictures and with the modern ones](images/art-direction-map.png)

## Perspective

**A roof is the undistorted ground plan of its building, moved straight up by the height; below it only the front wall
(south) is seen.** There is no side wall, no 45-degree slant and no vanishing point. The original leans every building to
the lower left, which distorts it; this projection shows height inside the lot too, which the renderer needs, because no
picture can overlap the tile behind it.

- What is `z` pixels high moves up by `z` pixels. This holds for everything that stands: houses, trees, signs, masts, the
  leaves of an open bridge, and all sprites. Only roads, rails, water and fields are flat.
- Everything that turns (airplane, ship, bus, train, helicopter, monster) is a small solid model that `solid()` of
  [`solid.px.js`](../tools/art/solid.px.js) draws for each heading, so perspective and light are the same in all of them.
- The helicopter is always in the air: nose down, skids free, the blades a turning veil. The airplane shows no wheels.

## Tile size

**32 pixels per tile**, for tiles and sprites; icons keep the size of the classic ones. At the zoom
level 32 (`ZoomLevels`) the map shows every pixel as it was drawn, and 16 and 8 are exact halves and quarters. The three
closer levels enlarge the pixels: 64 and 96 by a whole factor, 48 by one and a half, where smooth scaling evens the
borders. They show no more detail, so no picture is drawn finer for them. A picture is drawn at 32, never enlarged
from 16.

## Palette

[`tools/art/palette.px.js`](../tools/art/palette.px.js) holds all colors, in ramps from dark to light with a comment for
their role. No other file states a color, with one exception: the half-transparent veil of the turning rotor (`veil()`).

### Colors the map effects read

The shaders recognize things by the color of a pixel. A picture that breaks one of these rules glows, glitters or ripples
in the wrong place. The last three rules are about places instead:

|                                                              Rule                                                               |                                      Reason                                      |
|---------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------|
| On terrain, roads and rails only water is blue. Pools and fountains are turquoise and glass is teal, with more green than blue. | `wetPixel` in `TileShader.kt` finds the shore by blue, the small map its shimmer |
| On a building only `W`, `L`, `M` and `$` have a brightness of 200 or more; the lightest wall, paving and flower is `w`.         | `NightTint.LIGHT_LUMINANCE`: brighter pixels are the lit windows of the night    |
| Only flames (`8`, `9`, `$`) have a red of 240 or more with a blue of 32 or less.                                                | `NightTint` lets fire and explosions burn on at night                            |
| Solar panels are blue: at least 90 more blue than red.                                                                          | `PANEL_GLINTS` moves the glint of the sun over them                              |
| The mouth of a chimney that smokes lies at (16, 12) of its tile.                                                                | `ChimneyTiles`: there the smoke rises                                            |
| The control tower of the airport stands in the third tile of its top row and fills the tile with its asphalt.                   | `TileHeights` throws the long shadow from there                                  |
| The stands of the full stadium are a ring around the field, whose middle is (80, 60) of the picture.                            | `StadiumFlashes`: there the cameras flash                                        |

## Light and shadow

- **The sun stands at the upper left**: roofs are light with a lit edge at the top and left, front walls are one tone
  darker.
- **The picture holds only the short shadow on its own lot**, to the lower right and at most 9 pixels long.
- **The painted light stays** (maintainer decision of 2026-12-24): the effect `SHAPED_LIGHT` adds only what differs from
  it, so that no light is there twice: long shadows that follow the shapes, and at dusk and dawn the warm light of the
  low sun. It reads both from [the height pictures](#the-height-pictures).
- **The effects add the rest**, and a picture must not paint it: smoke, the shadow below sprites, foam,
  swaying trees, night and glow. All effects can be off, so a picture is complete without them.
- **Night is prepared by day**: a part of the windows is painted in lamp light (`L`). By day it is a pane in the sun, at
  night a lit window. There is no picture for the night.

![The city at night: the same pictures with the night tint](images/art-direction-night.png)

### The height pictures

Beside each tile sheet `tiles/<sheet>.png` lies a picture of the same size, `heights/<sheet>.png`, that tells how high
each pixel stands. It is no picture to look at:

| Channel |                                                   Meaning                                                   |
|---------|-------------------------------------------------------------------------------------------------------------|
| Red     | The height of the shown point above the ground, in pixels of the sheet. A front wall falls to 0 at its foot |
| Green   | How far the body goes on behind that point as the player looks, so that a sign throws a thin shadow         |
| Blue    | 255 where the picture has a painted shadow, which the effect does not darken again                          |
| Alpha   | 255 where the tile is drawn, else 0, so that a layer over another one keeps the height below                |

A place at the height z is drawn z pixels higher than its ground, so the pixel (x, y) stands on the ground at (x, y + z).
Water, land, woods (they sway) and networks are flat. A sheet without a height picture has the height of its tile
(`TileHeights`, scaled by `ShapedLight.pixelsOf`) everywhere; a set without any draws no shaped light at all.

**Nobody draws a height picture by hand.** The art files say which body stands where (`raised`, `standing`, `flat` in
[`relief.px.js`](../tools/art/relief.px.js)), and [`tools/relief.py`](../tools/relief.py) computes the heights from it.
`tools/draw_modern.py` writes pictures and heights in one run, so run it after every change of an art file; `--check`
covers both. The blocks, roofs, chimneys, trees and signs of `kit.px.js` tell their body themselves. A new shape of its
own is wrapped in `raised` with one of the `SHAPES` of `relief.py`; parts thinner than 4 pixels (ropes, beams) are
wrapped in `flat`, because the light walks in steps of 3 pixels and their shadow would be single dots.

![Without the effect, by day and at dusk](images/art-direction-shapes.png)

## Shores and woods

The map has no piece for an inner corner, so the edge pieces are drawn to meet there:

- **Shores** draw back to the land at both ends, so only a step of about 2 pixels is left where two ends meet open water.
- **Trees reach into a neighbor only in the middle of a side**, with the same tree on both sides (`ON_SIDE` in
  [`terrain.px.js`](../tools/art/terrain.px.js)); all others stay inside their tile. So no crown is cut, and the swaying
  trees move in one piece.
- **A wood ends inside its own tile beside everything that is no wood**, a road, a rail, a wire or a lot. The city keeps
  the tiles it has; the maps of the modern mode pick the piece from the four neighbors of the moment (`WoodEdges`), so
  building, bulldozing and undo change the edge at once. The classic mode shows the cut of the original.
- **Narrow woods have pieces of their own** (`wood_ends.png`, `ENDS` in `terrain.px.js`): a strip one tile wide, its end
  and a single tile. Their trees and shadows stay clear of the open sides, because a road may lie there.
- **The four parks of one tile are laid out**, not natural ground: they neither sway nor bend with the soft borders.

## What the pictures tell

**A player sees at once what a thing is**, without a letter and without knowing the game:

|            |              Ground and edge              |                                  Buildings                                  |
|------------|-------------------------------------------|-----------------------------------------------------------------------------|
| Homes      | lawn or earth, hedge or wooden fence      | windows, tiled roofs, gardens                                               |
| Shops      | light paving with a teal line             | awnings and shop windows; a giant thing on the roof (donut, sneaker, crown) |
| Industry   | dark asphalt with a yellow and black edge | **always a chimney**; saw-tooth roofs, tanks, sludge                        |
| Public     | lawn with a stone edge                    | one giant mark: star badge, flame, heart, clock, anchor, dinosaur           |
| Empty zone | the ground and the edge of its kind       | a sign with a house, a shopping bag or a gear                               |

**The value of the land changes everything**, not only the color of a wall. Industry has two values, the others four:

|           |             Poor              |           Plain            |                Good                |                Rich                 |
|-----------|-------------------------------|----------------------------|------------------------------------|-------------------------------------|
| **Homes** | dusty earth, trailers, slabs  | pale lawn, brick and tiles | green lawn, wooden cubes, solar    | villas, palms, pools, gold          |
| **Shops** | cracked slabs, stalls, neon   | gray paving, brick         | warm stone, glass, plants on roofs | light stone, red carpets, fountains |
| **Works** | old brick, rust, green sludge |                            |                                    | white halls, chips, rockets         |

**Density** is height and number of storeys, not more detail.

- **Cheerful**: every lot may have one joke (a rubber duck in the pool, a flying cow in the tornado, a donut at the
  police), and it must not hide what the building is.
- **No people and no moving vehicles in a picture**, because they would stand still. A full stadium holds up colored
  cards.
- **One main building with one mark, and at most five kinds of details.** No roads, rails or cars on a lot.
- **No emblem that is protected or belongs to a brand**: the hospital has a heart, not a red cross.

## Readability

Zone type, land value and density are told apart by brightness, edge and shape, not by color alone: at 32, 16 and 8 screen
pixels per tile and in gray ([accessibility rules](UI_GUIDELINES.md#accessibility-rules)). The small map averages a tile
to 3 × 3 pixels, so the ground of the three zones and the four values differs clearly.

![The city at 32, 16 and 8 pixels per tile and in gray](images/art-direction-sizes.png)

**Tool icons** show the thing itself in the same perspective. The three states differ in frame and brightness: the normal
one is a raised dark button, the selected one has bright ground in a thick white frame, the flat one is a light card. On the
last two a line of one pixel surrounds the motif, so that it stands out from its ground by 3:1.

## Animation

- A loop keeps the number of frames and the cells of its classic file, because `tiles.rc` addresses them. The part that
  moves is drawn by the function of its building with another phase (`moving()` in
  [`city.px.js`](../tools/art/city.px.js)), so it always fits the still picture around it.
- What moves: water, fire, the fountain, the radar, the lamp of the old factory, the atom of the nuclear plant, the ball
  of the match. Nothing flashes more than three times a second. The loops keep that at normal speed, where each picture
  stays for 125 ms; at fast speed they run five times as fast and still break the rule.
- The cars that the traffic effect drives (`CarPicture.drawRoofed`) have the shape of those painted in `traffic.png`
  and `wide_traffic.png`, and drive on the same lanes (`RoadLanes`); change them together.
- Smoke is an effect, therefore the `*_smoke_frames.png` of the modern set are empty. Where the effect does not run (no
  GPU, reduced motion, its switch off), the map draws a still plume over each working chimney (`StillPlume`), because
  smoke tells the player that industry works and pollutes.

![All sprites](images/art-direction-sprites.png)

## How pictures are made

**An agent writes them as code with [pxl](https://github.com/uilianks/pxl)** (maintainer decision of 2026-12-22): no
artist and no image model ([why](DRAWING.md#what-did-not-work-image-models)). pxl is a drawing tool only: not shipped, no
dependency of the build, not run by CI. It needs Node 22.18 or newer; the setup is in the head of
[`tools/draw_modern.py`](../tools/draw_modern.py).

```bash
uv run python tools/draw_modern.py                    # draws every picture and computes its heights
uv run python tools/draw_modern.py --check            # whether the committed pictures are those of the art files
uv run python tools/draw_modern.py --preview coal     # beside the classic picture, in build/art/preview/
uv run python tools/modern_city.py                    # an example city by day, at night, small, in gray: build/art/city-*.png
```

|            File in `tools/art/`             |                               What it draws                                |
|---------------------------------------------|----------------------------------------------------------------------------|
| `palette.px.js`, `kit.px.js`, `solid.px.js` | nothing by themselves: colors, blocks, roofs, windows, trees, solid models |
| `relief.px.js`                              | nothing: tells `tools/relief.py` which body stands where                   |
| `terrain.px.js`, `networks.px.js`           | land, water, shores, woods, disasters; roads, rails, wires, cars           |
| `homes.px.js`, `shops.px.js`, `works.px.js` | the three zones and the single houses                                      |
| `public.px.js`, `city.px.js`                | public buildings and power plants; their sheets and the animations         |
| `sprites.px.js`, `icons.px.js`              | everything that moves; the tool icons                                      |

A file keeps the name and the layout of its classic file; tiles and sprites have twice its size. `draw_modern.py` writes
the pictures into `game-images/modern/`, where the game takes them from, and checks them there.

**License**: every picture is an original work of the Micropolis contributors under GPL-3.0. Nothing is taken or traced
from another game or from the web; `image()` and `trace` of pxl are only for pictures this repository drew itself. A
picture that ships gets a row in `game-images/SOURCES.md` that names its art file.

## Before a picture is accepted

1. `draw_modern.py --check` passes and the color rules of the map effects hold.
2. It was seen in the example city beside its neighbors: by day, at night, on the small map, at three sizes and in gray.
3. Its edges fit every neighbor.
4. The maintainer has seen it.

