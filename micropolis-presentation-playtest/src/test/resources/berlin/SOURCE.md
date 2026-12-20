# Sources

`terrain.txt` ([format and frame](../../../../../docs/BERLIN.md)) is drawn from the water, parks and woods of
[OpenStreetMap](https://www.openstreetmap.org), fetched through the Overpass API on 2026-12-20.

© OpenStreetMap contributors, licensed under the [ODbL 1.0](https://opendatacommons.org/licenses/odbl/1-0/). The sketch
is a *Produced Work* of that data.

It is simplified to the map's tiles: canals are one tile wide, small ponds and green areas smaller than 3 × 3 tiles are
left out, and Tempelhofer Feld is land.

`1990-network.jsonl` builds the railways of [the frame](../../../../../docs/BERLIN.md#landmarks) and the main roads of
1990 as straight strokes of the rail and road tool. The courses of the streets are approximations of where they run; no
data was copied for them.

`1990-west.jsonl` builds the zones and buildings of West Berlin on top of it. Their districts follow the city, the
single tiles are made up.

`1990-east.jsonl` does the same for East Berlin, with two roads of its own to the districts that no main road reaches.

`2000-reunified.jsonl` closes the gaps of 1990, zones the former Wall strip and grows the city; the crossings follow
the rails and roads of the scripts above, and the single tiles are made up.
