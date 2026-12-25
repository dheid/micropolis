# Game design and enjoyment

What Micropolis takes from established game design literature to stay engaging, exciting, fun, pleasant and
beautiful. The binding rules are in [Rules](#rules); the other sections give the background and the
questions to ask. The summaries are our own words, written from general knowledge of these works, not from a fresh
reading; check the source before quoting one.

## Rules

The binding rules for every change to how the game plays, looks or sounds; AGENTS.md section 6.9 points here.

- **Fun first**: every change to the game answers one question with yes: *does it make the same moment more fluid,
  more exciting or more beautiful?* "Other games do it this way" alone is not a reason. Features the maintainer has
  decided on (recorded as issues), bug fixes, accessibility and changes that make the game faster or more efficient
  need no such answer.
- **Effects are switches**: every optional effect of the map is a constant of an `EffectSwitch` enum with a switch of its own in
  the settings (on at first except the night look; the day light is on at first and the two exclude each other (`GameOptions.withEffect`); stored as a setting of the player and not in the city file), and `EffectGate` shows it
  only in the modern mode, with a GPU where it needs one, and, where it moves, with no reduced motion, a running game,
  a visible window and no battery saving ([EXTENDING.md](EXTENDING.md#add-an-effect-of-the-map)).
  **Effect Quality** (Off, Low, High) switches them all at once, and the game steps it down by itself when the map is
  slow (`EffectBudget`, [EXTENDING.md](EXTENDING.md#add-an-effect-of-the-map)).
- **Two modes**: the classic mode is the original game, graphics and rules; the modern mode shows the same city with
  revised game graphics and deliberate deviations from the original, such as seasons, because players choose between
  the two (maintainer decision, [#226](https://github.com/dheid/micropolis/issues/226)). The modern mode is the default
  for new cities, the sample cities, the scenarios and files that store no mode, because players should see the current
  game first, and the classic mode is one switch away (maintainer decision of 2026-12-21, which replaces the classic
  default of #226). The scenarios, the sample cities and files that store no mode get only the modern look: their
  rules stay classic, so that their simulation does not change (maintainer decisions of 2026-12-21).
  There is one choice, not a separate view and rule mode. For now the mode covers the game graphics (map, tiles,
  sprites, animations, tool icons, mini map) and the sounds and music, not the desktop interface around the map.
  Classic mode keeps the simulation results and save files of the original; the city file stores the mode and its
  switches. The engine keeps the mode of a city as `CityOptions.mode` (a `GameMode`). The modern
  mode is a superset: everything the classic mode offers is also available in it, unchanged or
  optionally adapted (for example to its art direction), so that choosing the modern mode never costs a feature.
- **Deliberate deviations of the classic mode**, kept because the original rule would spoil the game:
  - The monster wades through rivers. The original also removes it over a plain river tile, and since it appears next to
    a river, most monsters vanish with their first step
    ([#379](https://github.com/dheid/micropolis/issues/379)).
  - The monster appears next to the river tile found for it. A typo in the original (`!done == 0`) puts every monster
    at the map center instead, and none without a river.
  - Buildings have a soft contact shade and tall ones throw a shadow ([rule](../AGENTS.md#69-game-design-and-enjoyment)).
    Both need a graphics card and have a switch in the settings; without them the picture is the original one.
- **Toggles**: aids, displays and changed rules can be switched off in the settings; the changed rules are all on when
  a new city starts in or a city switches to the modern mode, all off in a scenario, in a loaded file that stores no
  mode and in the classic mode, so that the original feel is always one click away; every deviation of the modern mode is a switch of its own, documented in the PR.
  - Roads and rails under power lines decay (`CityRule.DECAYING_POWER_CROSSINGS`,
    [#438](https://github.com/dheid/micropolis/issues/438)): a neglected transport budget shows everywhere, and the power
    line stays. The original never decays these crossings.
  - Police and fire stations protect what they reach along roads (`CityRule.ROAD_BOUND_COVERAGE`,
    [#394](https://github.com/dheid/micropolis/issues/394)): where a station stands is a planning decision. The original
    protects a fixed circle.
    While a police or fire station tool is in hand, the map marks the road tiles the new station would reach.
  - A trip takes the cheapest route over roads and rails (between stations only, see the train station below), at most
    60 tiles long (`CityRule.CHEAPEST_ROUTES`,
    [#391](https://github.com/dheid/micropolis/issues/391)): jams appear where the network has a bottleneck, and a bypass
    visibly helps. The original walks at random for at most 30 tiles.
  - A busy road costs a trip more, a jammed one four times an empty one (`CityRule.CONGESTION_COSTS`, only with
    cheapest routes, [#392](https://github.com/dheid/micropolis/issues/392)): a second road brings visible relief. A jam
    changes the way of a trip, never whether it arrives.
  - Every trip that arrives counts as a visit, and commercial and industrial zones with visits grow more readily
    (`CityRule.VISITS_DRIVE_GROWTH`, only with cheapest routes,
    [#393](https://github.com/dheid/micropolis/issues/393)): a place that people reach thrives.
  - Rails count as roads for the advice "More roads required" (`CityRule.RAILS_COUNT_AS_ROADS`,
    [#1257](https://github.com/dheid/micropolis/issues/1257)): a city whose zones are all connected by rail no longer
    gets the advice. Cities of the classic mode, scenarios and older files keep the original count.
  - The city can borrow money and pays interest on the debt (`CityRule.MUNICIPAL_LOAN`,
    [#1186](https://github.com/dheid/micropolis/issues/1186)): up to $10,000 of debt on every game level, 10 % interest
    per year, accrued every week on the debt of that week and paid once a year with the settlement of the tax year;
    interest the funds cannot cover is added to the debt, and the funds never drop below zero. Repaying works at any
    time and with the rule off, a debt left over stays and keeps costing interest, so that switching the rule is no way
    to cancel it. A way out for a player short of funds that costs something later.
  - A rail has a capacity (`CityRule.RAIL_CAPACITY`, only with cheapest routes,
    [#1303](https://github.com/dheid/micropolis/issues/1303)): every trip adds 12 to the traffic of the rail tiles it
    saves, a quarter of the 50 of a road trip, so a rail carries about four times what a road does. With congestion
    costs a busy line costs further trips more, like a busy road, and a rail never calls the police helicopter. Trains and cars are
    counted apart, so a busy line puts no cars on a road beside it and does not make that road dearer. The
    original lets a rail carry any number of trips at no cost, so that a single track between the zones beats a city of
    roads; here it stays the answer to a jammed corridor, but not to a whole city.
  - Full destinations send trips on (`CityRule.FULL_DESTINATIONS`, only with cheapest routes and visits driving growth,
    [#1285](https://github.com/dheid/micropolis/issues/1285)): a trip first searches a destination whose visits are
    below `FULL_VISITS` (192, three quarters of the range, about 12 arrivals without a decay), on the same roads and
    within the same limits as today; only if there is none, it ends at the nearest one as before, so the rule changes
    where a trip ends, never whether it arrives. The original sends every trip of a quarter to the single nearest shop,
    whatever it holds; here a second commercial area relieves the roads to the first.
  - Busy rail lines pollute (`CityRule.RAIL_NOISE`, only with rail capacity and cheapest routes,
    [#1304](https://github.com/dheid/micropolis/issues/1304)): a rail tile of a density above 64 emits 25, above 192 it
    emits 37, half of what a road of light (50) and of heavy traffic (75) emits in the tile data (the half of 75 rounded
    down), so that land beside a main line is worth less and the best-known exploit of the original, a city of nothing
    but tracks with the best land values for free, no longer works. An idle track emits nothing, and the query names
    `BUSY_RAILS_NEARBY` when rails are the main source of the pollution of a place.
  - Only a building with power lifts a cap (`CityRule.WORKING_LANDMARKS`,
    [#1306](https://github.com/dheid/micropolis/issues/1306)): the stadium, the seaport and the airport lift the cap
    of residential, industrial and commercial demand only while they are powered. The original counts a building that
    merely exists, even one that stands dark in a corner, so the cap is a fee paid once. The census keeps the plain
    counters, which the assessed value and the chronicle read, beside the new `WORKING_STADIUM`, `WORKING_SEAPORT` and
    `WORKING_AIRPORT`.
  - Ports bring customers (`CityRule.PORT_TRADE`,
    [#1322](https://github.com/dheid/micropolis/issues/1322)): each seaport raises the projected industry of the
    demand forecast by 5 percent and each airport the projected commerce by 5 percent, at most four ports of a kind
    count (`DemandForecast`), so that a second port is worth building but ports cannot replace residents. The caps
    of the demand are unchanged; the plain `SEAPORT` and `AIRPORT` counters count, powered or not.
  - Only a seaport at the water brings trade (`CityRule.SEA_TRADE_NEEDS_WATER`,
    [#1399](https://github.com/dheid/micropolis/issues/1399)): with `PORT_TRADE` a seaport counts for the demand only
    if water is among the 20 tiles around it (`COASTAL_SEAPORT`), because no ship reaches a harbor in dry land, so its
    place becomes a decision. It still lifts the cap of industry, so that a map without water stays playable to the
    end, and the tool still builds it anywhere, as the original does; the query names `PORT_WITHOUT_WATER` instead.
  - Lost power is said at once (modern mode, an aid and no rule, [#1400](https://github.com/dheid/micropolis/issues/1400)):
    when at least three zones are cut off from the power, the notice "Power Outage" says so within two weeks and shows
    a dark zone in the middle of them, once for an outage and again when three more are dark. Zones built without
    power and bulldozed zones do not count. It switches off with the explanations of problems.
  - A grid near its limit is announced (modern mode, an aid and no rule,
    [#1287](https://github.com/dheid/micropolis/issues/1287)): when the plants of a grid supply at least 90 % of their
    capacity, the advisor says so in week 33 of its cycle, so that the next blackout does not come without a warning.
    With separate grids the fullest one counts (`PowerSupply.getPowerUsePercent`). A full grid is left to the brownout
    report, also while another one is nearly full, and a blackout to its advice.
  - Rising crime and pollution are announced (modern mode, an aid and no rule,
    [#1290](https://github.com/dheid/micropolis/issues/1290)): when the value of the history is at least a quarter above
    that of a year ago and at least half the limit of the hard warning (crime 50, pollution 30), the advisor says so in
    week 43 (crime) or 36 (pollution) of its cycle, so that the collapse shows a course (`RisingTrend`). While the hard
    warning applies, only that one is told. The notice opens when the warning first appears.
  - Running out of money is announced (modern mode, an aid and no rule,
    [#1291](https://github.com/dheid/micropolis/issues/1291)): when the funds are above 0 but below the loss of the last
    tax year, the advisor says so in week 52 of its cycle and names taxes, department funding and roads and rails as
    levers. The notice opens when the warning first appears.
  - A declining district is announced (modern mode, an aid and no rule,
    [#1337](https://github.com/dheid/micropolis/issues/1337)): in the first week after the year turned, the advisor looks
    for the largest group of blocks, joined by their edges, whose land value has fallen for three years in a row. From 8
    blocks on it names the block nearest to the center of the group (`DeclineSurvey`), at most once a year. The notice
    opens when the warning first appears.
  - The query explains failing trips (with cheapest routes, [#1277](https://github.com/dheid/micropolis/issues/1277)):
    a residential, commercial or industrial zone shows `NO_ROAD` when no road or rail touches it
    (`NO_ROAD_OR_STATION` where people walk to train stations and none with power is in reach either) and
    `NO_DESTINATION_IN_REACH` when its trips find no destination within 60 steps (`TripRoads.MAX_ROUTE_STEPS`), both
    first in the list. It searches the plain roads, so a jam never causes either; the random walk of the original has
    no fixed answer, so without the rule the query names neither.
  - The query names two limits of growth ([#1308](https://github.com/dheid/micropolis/issues/1308), `GrowthLimits`, in
    both modes and without changing the simulation): `LAND_VALUE_LIMITS_SIZE` for a commercial zone that is as large as
    its land value allows and `SPARSE_NEIGHBORHOOD` for eight houses that wait for a denser neighborhood. Only a
    powered zone with demand and without a failing trip gets them, because otherwise the remedy would not make it grow.
  - A zone grows or shrinks, never both (`CityRule.STEADY_ZONES`,
    [#1309](https://github.com/dheid/micropolis/issues/1309)): a zone whose score (demand plus place) is above 0
    never shrinks and one below 0 never grows; at exactly 0 it stays. The original lets both happen between −350 and
    350, so buildings of an average district rise and fall by the dice. The odds inside each side stay as they are;
    fewer random numbers are drawn.
  - Eight houses grow into an apartment block (`CityRule.HOUSES_GROW_INTO_BLOCKS`,
    [#1307](https://github.com/dheid/micropolis/issues/1307)): a residential zone with eight houses becomes the
    smallest block as soon as it decides to grow; the original also needs a population density above 64 around it,
    which nothing in the game shows. The pollution limit and the value class stay.
  - Homes and shops take the look of their neighborhood (`CityRule.BUILDINGS_FOLLOW_NEIGHBORHOOD`,
    [#1380](https://github.com/dheid/micropolis/issues/1380)): a powered full-size home or shop that neither grows nor
    shrinks moves one of the four value classes towards the class of its clean land value, once that is 10 past a
    limit, with odds of 1 in 6 per evaluation. Only the picture changes, not the people in it. The original picks the
    class only when a building grows or shrinks, so the densest homes keep the look of the day they were built.
  - Factories cluster together (`CityRule.INDUSTRIAL_CLUSTERS`,
    [#1373](https://github.com/dheid/micropolis/issues/1373)): every other industrial zone center within 4 tiles in each
    direction adds 50 to the location score of an industrial zone, at most 8 neighbors (+400, about the classic band of
    350, so that a full park is clearly favored while demand still decides). A lone factory grows as in the original,
    pollution stays the counterweight of a large park and no random draw changes. The original gives industry the same
    score everywhere with a road.
  - The housing problem follows the demand (`CityRule.HOUSING_FROM_DEMAND`,
    [#1316](https://github.com/dheid/micropolis/issues/1316)): citizens complain about housing in proportion to the
    residential demand, `max(0, valve) * 255 / 2000`, instead of the average land value times 0.7, which made a
    flourishing city complain more and which no decision of the player could remove. No random draw changes.
    The texts then speak of a housing shortage instead of costs, and the evaluation says what helps while it is the
    top problem ([#1376](https://github.com/dheid/micropolis/issues/1376), `HousingWording`).
  - Exact surveys (`CityRule.EXACT_SURVEYS`, [#1321](https://github.com/dheid/micropolis/issues/1321)): the approval of
    the mayor is the expected share of the score (`score * 100 / 1001`) and the votes on the problems are
    `severity * 100 / total` instead of being rolled, so an unchanged city shows the same numbers every year. The
    evaluation draws no random number, so the rest of the simulation gets other ones.
  - A small loss of residents costs few points (`CityRule.LOSSES_COUNT_BY_SHARE`,
    [#1388](https://github.com/dheid/micropolis/issues/1388)): when residents leave, the score falls by the share that
    left. The original takes a flat 5 % on top, so a grown city that goes up and down a little is punished again and
    again. Growth and a stable population are scored as before.
  - A hospital and a church take separate plots (`CityRule.SEPARATE_SERVICE_PLOTS`,
    [#1310](https://github.com/dheid/micropolis/issues/1310)): when a city needs both, an empty residential zone
    becomes the hospital and the church waits for the next empty zone, instead of replacing the hospital in the same
    step, which the original does. The random draws stay the same.
  - Hospitals and churches stay (`CityRule.STEADY_SERVICES`, [#1413](https://github.com/dheid/micropolis/issues/1413)):
    a hospital or a church is removed only when the city has two too many of it, so one spare building stays. The
    original removes one that is one too many, within weeks, and builds another elsewhere when the residents come back,
    which makes the land value around it go up and down. Two too many are still removed at the same odds, and a single
    surplus draws no random number.
  - Good fire coverage prevents fires (`CityRule.FIRE_PREVENTION`,
    [#1299](https://github.com/dheid/micropolis/issues/1299)): where the fire coverage of the tile picked for a random
    fire is above 100, no fire breaks out, without a message and without a second draw in its place. Fires of crashes,
    explosions, earthquakes, scenarios and the disaster menu break out as before.
  - A well covered fire spreads half as often (`CityRule.FIRE_CONTAINMENT`,
    [#1314](https://github.com/dheid/micropolis/issues/1314)): where the fire coverage of a burning tile is above 100,
    a neighbor picked by the first draw catches fire only if a second draw of one in two agrees, so a fire station
    beside a fire stops a district from burning down. The second draw is made only then.
  - The wind drives fires (`CityRule.WIND_SPREADS_FIRE`,
    [#1330](https://github.com/dheid/micropolis/issues/1330)): of the eight draws of a neighbor, a burning tile ignites
    the one downwind of the month's prevailing wind on two, the one upwind on none and the two sides on one as before. The
    number of draws is the same as without the rule.
  - The wind shows in the look of the modern mode ([#1332](https://github.com/dheid/micropolis/issues/1332)): the
    clouds and their shadows drift where the wind of the month blows, and the crowns of the woods lean east or west with
    it (they swing to both sides in a wind to the north or south), also with the two wind rules switched off.
  - A money shortage is shared (`CityRule.SHARED_SHORTAGE`, [#1320](https://github.com/dheid/micropolis/issues/1320)):
    when the funds and the tax income do not pay the whole budget, roads, fire department and police each get the same
    share of what they asked for (rounded down), instead of roads first, fire second and the police the rest, which
    wiped out the police at once in a short year. With enough money nothing changes.
  - A well covered nuclear plant does not melt down by chance (`CityRule.PROTECTED_REACTORS`,
    [#1318](https://github.com/dheid/micropolis/issues/1318)): with a fire coverage above 100 at the center of the
    plant the random meltdown is ruled out and not drawn. Meltdowns of the disaster menu and of scenarios stay.
  - Chance gives a respite (`CityRule.DISASTER_RESPITE`, [#1300](https://github.com/dheid/micropolis/issues/1300)): for
    two years (96 weeks) after a random strike with an outcome other than "nothing", no further one is drawn, so
    that the player can rebuild and prepare. Disasters from the menu, of scenarios and accidents neither wait nor start a
    respite, and a loaded city starts without one.
  - Ships and aircraft do not crash by chance (`CityRule.CAREFUL_PILOTS`,
    [#1410](https://github.com/dheid/micropolis/issues/1410)): a ship without a way ahead turns back instead of being
    wrecked (without a way back either, it leaves the map), and airplanes and helicopters pass each other, instead of
    starting fires the player can only prevent by switching all disasters off. Monsters, tornadoes and the disaster menu
    still destroy them.
  - A monster heads for its target (`CityRule.PURPOSEFUL_MONSTER`): it turns the shorter way towards the worst
    pollution instead of to a random side. As it wanders less, it then tramples on to random places until 1000 steps
    are over and only then goes home, so that it destroys about as much as before: 281 instead of 258 tiles on average
    in 1392 instead of 1558 steps (1000 seeds on a map of woods, no fire spreading).
  - A tornado follows a track (`CityRule.TORNADO_TRACK`): it takes a random heading and turns now and then by one eighth,
    instead of creeping south-east as the uneven steps of the original make it. It is tuned to destroy about as much: 65
    instead of 55 tiles on average (measured the same way).
  - Ships, trains and aircraft keep their course (`CityRule.STEADY_COURSES`): a ship looks for the channel straight
    ahead first and then with the smallest turn, a train goes straight on at every second junction and turns left as often as right, a helicopter flies on
    to another place once it reached its target instead of circling there until it goes home, and aircraft keep a
    heading up to 35 degrees off instead of swinging between two. In a played city (40 seeds) the helicopter
    circled for 1128 of its 1652 steps before and for none with the rule, and the trains turned left 1882 and right 1298 times before,
    1363 and 1228 times with it.
  - The bulldozer clears radioactive land (`CityRule.RADIATION_CLEANUP`,
    [#1319](https://github.com/dheid/micropolis/issues/1319)): it turns a radioactive tile into dirt for 100 per tile,
    shown in the preview of the stroke like every other cost, instead of refusing it as the original does. Without the
    rule, and for every other tool, such a tile stays.
  - A power shortage darkens the far end (`CityRule.NEAREST_POWER_FIRST`,
    [#1315](https://github.com/dheid/micropolis/issues/1315)): when the plants cannot feed the whole grid, the grid is
    walked breadth-first from all plants at once (north, east, south, west), so that the tiles nearest to a plant keep
    their power and the farthest ones go dark, instead of a district in the middle, which the line-by-line walk of the
    original switches off. Returning to a branch costs no tile of power either. A grid with enough power is powered as
    before.
  - Each power grid lives on its own plants (`CityRule.SEPARATE_POWER_GRIDS`,
    [#1409](https://github.com/dheid/micropolis/issues/1409)): a plant feeds only the grid it is connected to, instead of
    all plants of the city filling one pool for all grids, so that a plant connected to nothing helps nobody and one
    district cannot use up the power of another. Each grid that is short darkens its own far end. It has an effect only
    together with `CityRule.NEAREST_POWER_FIRST`.
  - Public buildings are valued (`CityRule.VALUED_PUBLIC_BUILDINGS`,
    [#1311](https://github.com/dheid/micropolis/issues/1311)): every tile of a hospital, a church and a stadium adds 15
    to the natural features of its block, as a block of woods does, so the land value around it rises. Without the rule
    they count only as developed land with their pollution.
  - Woods and parks filter pollution (`CityRule.GREEN_FILTERS_POLLUTION`,
    [#1302](https://github.com/dheid/micropolis/issues/1302)): in the pollution of its block, a tile of woods counts
    −4 and a tile of a park (a lawn or a fountain of the park tool, or any tile of a large park) −8; a place never falls below 0. A belt of trees
    between industry and housing then helps, as players expect. The average pollution counts every place that would be
    polluted without the greenery, so that a park never raises it. In the original, woods and parks change only the land
    value.
  - Pollution drifts with the wind (`CityRule.WIND_DRIFTS_POLLUTION`,
    [#1329](https://github.com/dheid/micropolis/issues/1329)): after it has spread, the pollution moves one block (2 × 2
    tiles) in the direction the prevailing wind of the month blows to, so that factories upwind of homes hurt them more
    than factories downwind. What drifts over the edge of the map is lost. In the original there is no wind.
  - Fountains are green (`CityRule.FOUNTAINS_ARE_GREEN`,
    [#1397](https://github.com/dheid/micropolis/issues/1397)): every tile of a fountain of the park tool adds 15 to the
    natural features of its block, as a lawn does, so the land value around it rises like around a park. The tool still
    picks a fountain one time in five, so the player gets no bonus on top. Without the rule, a fountain values like bare
    land, as in the original.
  - The city center moves slowly (`CityRule.SLOW_CITY_CENTER`,
    [#1312](https://github.com/dheid/micropolis/issues/1312)): the center from which land value and the attraction of
    shops are measured moves at most one tile per scan towards the center of mass of the zones, instead of jumping
    there. The first scan with zones of a new or loaded city (and the first after the city had none) still sets it
    directly; the checkpoint keeps whether the center is known.
  - Built-up districts are small centers of their own (`CityRule.DISTRICT_CENTERS`,
    [#1398](https://github.com/dheid/micropolis/issues/1398)): the original has one center, so a district far from it
    stays poor whatever the player builds there. With the rule each land value scan counts the zones and buildings,
    empty ones too, in each block of 8 × 8 tiles and smooths the counts once with the neighbor blocks. The count, at most
    4, gives a district distance that replaces the distance to the city center wherever it is smaller, so no land loses
    value and the best district stays below the main center:

    | Smoothed count | Distance | Land value before terrain, pollution and crime |
    |---:|---:|---:|
    | 0 | 32 | 8 |
    | 1 | 27 | 28 |
    | 2 | 22 | 48 |
    | 3 | 17 | 68 |
    | 4 or more | 12 | 88 |

    Residents are not counted, because a distant district stays poor and would never get any. The counts are no state,
    and the attraction of shops still measures from the one center.
  - Unemployment raises crime (`CityRule.UNEMPLOYMENT_CRIME`,
    [#1313](https://github.com/dheid/micropolis/issues/1313)): the unemployment rating of the evaluation (0 to 255,
    `Unemployment.rating`) divided by 8 is added to the crime of every place before the police is subtracted, at most
    31, about a quarter of the base of 128; more jobs than residents add nothing. Work for the residents then lowers
    crime like a police station does. The original rates crime from land value, density and police only.
  - Power flows at once (`CityRule.POWER_FLOWS_AT_ONCE`,
    [#1371](https://github.com/dheid/micropolis/issues/1371)): the original powers a connected zone only with the
    weekly power scan and the map scan after it, up to two weeks of simulation later, so the no-power symbol keeps
    blinking. With the rule, a tool action that touches a tile that conducts power (a line, a plant, a zone, a road or
    rail over a line, the bulldozer, taking back or doing again) scans the power once, after all its tiles are set (a
    drag is one action), and every zone whose state changed gets or loses its power bit at once. The scan finds the
    plants on the map itself and spends the capacity of those, so the census, the list of plants of the map scan, the
    brownout message and the random numbers stay untouched, and the weekly scan goes on as before; the result depends
    only on the map, so the same city, seed and actions give the same city. Without the rule, and in the classic mode,
    not one scan runs more.
  - Demand turns quickly (`CityRule.DEMAND_TURNS_QUICKLY`,
    [#1385](https://github.com/dheid/micropolis/issues/1385)): while a demand is on its way back to 0, it moves three
    times as fast and stops at 0; away from 0 it moves as in the original. A player who removes the cause, for example
    lowers the taxes, sees the answer within months. The original creeps back from its lower limit.
  - Landmarks lift their cap at once (`CityRule.LANDMARKS_LIFT_AT_ONCE`,
    [#1379](https://github.com/dheid/micropolis/issues/1379)): every week, a stadium, seaport or airport that the
    census counts lifts the cap of its demand, with `WORKING_LANDMARKS` only a powered one. The original notices it
    only when the advisor looks for it, up to 64 weeks later. Caps are still set only in those weeks.
  - A trip starts on every road beside a zone (`CityRule.TRIPS_USE_ALL_ROADS`, only with cheapest routes,
    [#1412](https://github.com/dheid/micropolis/issues/1412)): the original, and the cheapest routes without the rule,
    start every trip on the first road found clockwise around the zone, so a stub or dead end there fails all trips
    although a street to the shops touches the other side, and a jammed street there stays jammed although a new one
    passes the other side. With the rule, one search starts from all roads and rails around the zone at once and takes
    the cheapest way; with `CONGESTION_COSTS` a jammed start costs more than an empty one, so a second street beside
    the zones takes trips off the first. The query tool shows the same route.
  - Good services ease the taxes (`CityRule.SERVICES_ATTRACT`,
    [#1374](https://github.com/dheid/micropolis/issues/1374)): with at least one police and one fire station and both
    departments at full strength, the tax rate pulls the demand of all three zone kinds down as if it were one percent
    lower, never below 0. The income, the coverage and the score stay as they are, and underfunding costs nothing more
    than before. The original counts only the tax rate, not what the city does with the money.
  - Trips need a destination (`CityRule.REACHABLE_DESTINATIONS`, only with cheapest routes,
    [#1372](https://github.com/dheid/micropolis/issues/1372)): a residential or industrial zone with residents or work
    grows only while a destination is in reach of its trips, also in a step in which it sends no trip, searched as the
    query tool searches. It does not shrink because of it, an empty zone still gets its first house or factory (or
    hospital or church), and a zone without a road is treated as before. A commercial zone never grew after a failed
    trip. The original grows homes and factories on a road that leads nowhere.
  - Destroyed zones stay zoned (`CityRule.RUINED_ZONES_REGROW`,
    [#1411](https://github.com/dheid/micropolis/issues/1411)): a residential, commercial or industrial zone whose center
    is hit by fire, a flood, a monster or a tornado keeps an empty center instead, so the loss hurts but the player need
    not clear and zone again. Lots of an empty residential zone with rubble, or with a leftover tile of a destroyed
    large residential building, count as free and take houses. The center of an empty zone stays as it is. Rubble
    conducts no power, so a zone surrounded by rubble needs a power line.
  - Zones need a road (`CityRule.ZONES_NEED_ROADS`,
    [#1389](https://github.com/dheid/micropolis/issues/1389)): a residential, commercial or industrial zone that no
    road or rail touches and no train station in walking distance serves counts like one without power: it never grows, also gets no hospital or church, and declines
    only when an evaluation is due, instead of losing a level at its next trip. The original grows houses on an empty
    zone without a road and tears a building down within weeks.
  - Citizens accept fair taxes (`CityRule.FAIR_TAXES_ACCEPTED`,
    [#1387](https://github.com/dheid/micropolis/issues/1387)): the citizens complain about taxes only as far as the rate
    takes from the demand (7 % is neutral on the easy level, 6 % on medium, 5 % on hard), never more than without the
    rule. The original rates every rate as a problem, so "taxes" is always on the list and tells the player nothing.
  - Pollution counts where people live (`CityRule.POLLUTION_AT_HOMES`,
    [#1386](https://github.com/dheid/micropolis/issues/1386)): the citizens complain about the pollution at the
    residential zone centers, weighted by their residents, instead of the average over every polluted place. Only the
    complaint and, through it, the score change.
  - Wind power (`CityRule.WIND_POWER`, [#398](https://github.com/dheid/micropolis/issues/398)): a wind power plant
    of one tile costs 500, supplies 30 tiles and pollutes nothing, the first building that the original does not have.
    It gives a small or clean town a cheap start and is too weak to replace the large plants.
  - Solar power (`CityRule.SOLAR_POWER`, [#1143](https://github.com/dheid/micropolis/issues/1143)): a solar power plant
    of 3 by 3 tiles costs 4000, supplies 325 tiles, pollutes nothing and needs no upkeep. It is a clean alternative to
    coal that costs more for less power.
  - Culture (`CityRule.CULTURE`, [#396](https://github.com/dheid/micropolis/issues/396)): a museum of 3 by 3 tiles costs
    2000. While it has power, it raises the land value around it, in a circle like the coverage of a station, so that
    residents have a reason to build more than services. An open-air stage (1500, needs power) and a large park (800,
    needs no power, placed and bulldozed as one) of 3 by 3 tiles do the same with less strength ([#1141](https://github.com/dheid/micropolis/issues/1141)):
    beside them the land gains about 27 (museum), 19 (stage) and 13 (large park) points.
  - Train station (`CityRule.TRAIN_STATIONS`, [#1145](https://github.com/dheid/micropolis/issues/1145)): a station of 3 by
    3 tiles costs 1500 and needs power. With cheapest routes, trips use rails only between stations
    ([#400](https://github.com/dheid/micropolis/issues/400)): they change between road and rail only at a station with
    power, enter and leave it on any side and pay a normal step of 10 for each of its tiles; without power its tiles are
    no way. A step on a rail costs 5 (`TripRoads.RAIL_STEP_COST`), so a line pays off from a few tiles on. A level
    crossing is a road for cars and a rail for trains, so no trip changes there. Trips neither start nor end on a rail:
    a zone beside rails only has no road, and a destination counts beside a road or a station. As with the wide road,
    the cheaper step only counts in the first search; the last resort costs every tile the same, so that a cheaper
    but longer line never puts a destination out of reach. A station tile takes no density and makes no noise. While a
    city has rails and no station, the advisor asks for stations instead of more rails (`NEED_STATIONS`, in week 19 of
    its cycle of 64 weeks). The random walk of the original steps between road and rail anywhere.
  - People walk to train stations (`CityRule.WALK_TO_STATIONS`, needs the train station and cheapest routes): a station
    with power serves the zones up to 6 tiles from its sides without a road (`StationWalks.REACH`; the square of 15 by 15
    tiles holds up to 24 zones), at both ends of the ride. Without it every zone would need a road or a station of its
    own beside it. People walk straight on, whatever lies in between, water too. A tile on foot costs 15
    (`TripRoads.WALK_STEP_COST`, a road 10), so a short trip takes the road and a station in the middle of its district is
    best; the walk counts neither as a step of the 60 nor in the last resort. Who walks at both ends has to ride: a single
    station does not connect homes and shops around it. The visits of a station count for every shop and factory it
    serves. While the tool is in hand, the map marks the zones the station would serve. A reach of 6 was measured with 90
    zones around two stations, of which it serves 44, over 10 years (average of three seeds): 13,600 people, against
    18,500 in a town of 96 zones along roads; a reach of 8 gave 25,900 and so made roads pointless.
  - City hall (`CityRule.CITY_HALLS`, [#397](https://github.com/dheid/micropolis/issues/397)): a city hall of 3 by 3
    tiles costs 5000 and needs power; a city may have any number. While it has power it is another center of the city:
    land value and shops take the distance to the nearest hall where that is shorter than to the center of mass. So a
    second district, for example across a river, can be worth as much as the old center. A query on a city hall also
    opens the city evaluation ([#1142](https://github.com/dheid/micropolis/issues/1142)), powered or not.
  - Wide road (`CityRule.WIDE_ROADS`, [#1144](https://github.com/dheid/micropolis/issues/1144)): costs 30 a tile and
    twice the upkeep of a road, joins normal roads and crosses power lines as they do, but neither water nor rails. Drawn
    over a normal road it replaces it at the same price, without the bulldozer. With
    cheapest routes and congestion costs it is the main road ([#399](https://github.com/dheid/micropolis/issues/399)): a step onto it
    costs a trip 7 instead of 10, and a trip adds a quarter of the density to it (12 instead of 50, as on a rail), so it
    jams at about four times the traffic; without those rules it only looks different. Half the density was too little to
    see: measured over 4 years (average of eight seeds) with the busiest fifth of the roads made wide, those roads had
    heavy traffic 34 % of the time in Haight and 43 % in Kyoto, against 70 % as normal roads and 13 % with a quarter.
    The width never changes which destinations a trip can reach. A busy wide road pollutes like a busy road. It shows its traffic as a normal road does: with driving cars (`TrafficFlow`) or, where
    those are off (pause, reduced motion, battery saving, far zoom), with cars painted on its tiles. As it takes a quarter
    of the density, the same trips pollute less, and because the decay of the traffic is that of a normal road, a wide road
    with few trips empties almost completely.
  - Landmarks (`CityRule.LANDMARK_REWARDS`, [#265](https://github.com/dheid/micropolis/issues/265)): every city class from
    town to megalopolis earns one decorative tile, in this order: founders' statue, grand fountain, clock tower,
    triumphal arch, golden obelisk (`Landmark`). They cost nothing beyond clearing rubble, and a city has one of each;
    a landmark that is bulldozed, after a question, can be placed again. A landmark changes no number: the scan of the
    land value counts it like bare land. A class counts as reached for good, even when the city shrinks, because a reward
    that is taken back would be a punishment.
- **Aesthetic consistency**: the classic mode (map, tiles, sprites, animations, tool icons, sounds and music) keeps the
  look and sound of the original: color palette, resolution, sound quality and style. That fixes what the player sees
  and hears, not how it is made: the renderer may use the GPU, shaders, layers and caches in both modes. The modern
  mode may differ in palette, resolution, sound quality and style and may use what the original could not (lighting,
  shadows, particles, weather, smooth motion, higher resolution; milestone
  [Modern rendering](https://github.com/dheid/micropolis/milestone/30)), but follows one
  [art direction](ART_DIRECTION.md), one [sound direction](SOUND_DIRECTION.md) and one [music direction](MUSIC_DIRECTION.md) of its own, keeps the map readable and
  respects the reduced motion setting. The user interface around the map (windows, dialogs, menus, buttons) may be made somewhat more attractive. Accessibility ([UI rules](UI_GUIDELINES.md#accessibility-rules)) comes first where the
  two conflict.
- **Experience first** (MDA): a design issue names what the player should feel, and a rule change is checked for the
  behavior it produces in a running city, not only for the rule itself.
- **Core loop first** (30 seconds of fun): zoning, connecting and watching growth must be enjoyable by itself; polish
  it before adding features, and vary its context instead of repeating it.
- **Meaningful play**: every player action has a visible result now and a consequence later.
- **Learning and flow**: the city brings new problems as it grows, challenge stays between boring and overwhelming,
  and solved chores are not asked for again.
- **Autonomy and competence** (SDT/PENS): several ways to succeed, understandable causes, controls that need no
  thought, and goals the player may ignore.
- **Game feel**: immediate and predictable response; sound and animation confirm actions and never delay or hide them.
- **Beauty**: new graphics and sounds keep the map readable.
- **Cursed problems**: when two promises to the player contradict each other, say so in the issue and decide which
  one gives way, instead of compromising both by accident.
- **Playtest**: a change to how the game plays is tried in a running game by playing, and the PR reports what was
  observed, because tests cannot judge fun. The headless playtest ([PLAYTESTING.md](PLAYTESTING.md))
  helps to reproduce and measure, not to judge fun.
- **No manipulation**: no habit or pressure tricks (daily rewards, waiting timers, pull-back notifications).
- **Highscores without pressure**: the lists record results and keep them. They have no streaks, no reminders and no
  reward that changes the simulation, and nothing is lost when nobody looks: a result stays in its list whether the
  player returns or not. The rules that count are stated in the window and in the manual, so that a list is honest
  without anything that pulls the player back ([#1581](https://github.com/dheid/micropolis/issues/1581)).

## Checking classic assets

New assets of the classic mode are checked against the existing ones (the measured style and how to draw in it:
[DRAWING.md](DRAWING.md)):

|    Aspect     |                                Check against the existing assets                                 |
|---------------|--------------------------------------------------------------------------------------------------|
| Color palette | Colors of the existing tiles and sprites; no gradients or translucency the original does not use |
| Resolution    | Same tile and icon pixel sizes; no anti-aliased or vector-smooth art among pixel art             |
| Sound quality | Sample rate, bit depth and length in the range of the existing sounds                            |
| Style         | Same perspective, outlines and level of detail; put old and new side by side in the PR           |

The graphics and sounds of the modern mode are not bound to the palette, resolution, sound quality and style above.
They follow [one art direction](ART_DIRECTION.md) and [one sound direction](SOUND_DIRECTION.md) of their own, so that they look and sound like one game, and keep the map readable.

The user interface around the map (windows, dialogs, menus, buttons) may look somewhat nicer, for example in
spacing, colors and frames, as long as they do not compete with the map. How dialogs are laid out is described in
[UI_GUIDELINES.md](UI_GUIDELINES.md#dialog-layout-and-visual-hierarchy).

Accessibility wins where it conflicts with this, for example larger text or higher contrast; offer such a deviation
as an option where possible.

## Frameworks and sources

|                                                        Source                                                        |                                              Core idea                                              |                                            For Micropolis                                            |
|----------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------|
| Hunicke, LeBlanc, Zubek, *MDA* framework                                                                             | Designers build mechanics, mechanics produce dynamics, players feel aesthetics                      | State the wanted experience first, then check which dynamics a rule change causes                    |
| Jesse Schell, *The Art of Game Design: A Book of Lenses*                                                             | Look at a design through many questions ("lenses"); the experience is the product, not the game     | Use the questions below in design issues and reviews                                                 |
| Raph Koster, *A Theory of Fun for Game Design*                                                                       | Fun is the pleasure of learning patterns; a fully mastered pattern bores                            | New problems as the city grows; no chores the player has already solved                              |
| Katie Salen, Eric Zimmerman, *Rules of Play*                                                                         | Meaningful play: actions have results that are discernible and integrated into the larger game      | Every action visibly does something now and matters later                                            |
| Tynan Sylvester, *Designing Games*                                                                                   | Mechanics create events, events create emotions; value comes from change in something players value | Let stories emerge from interacting systems rather than scripts; test early and iterate              |
| Steve Swink, *Game Feel*                                                                                             | Real-time control of virtual objects in a simulated space, emphasized by polish                     | Immediate, predictable response to mouse and keys; sound and animation that support the action       |
| Mihály Csíkszentmihályi, flow                                                                                        | Absorption when challenge matches skill, goals are clear and feedback is immediate                  | Difficulty levels and speeds the player controls; no interruptions in the middle of a building phase |
| Self-Determination Theory, PENS model (Ryan, Rigby, Przybylski)                                                      | Lasting motivation comes from competence, autonomy and relatedness; controls must be intuitive      | Many valid ways to build, understandable consequences, a city the player feels is theirs             |
| "30 seconds of fun" (Jaime Griesemer, *Halo*)                                                                        | A short core loop must be enjoyable and then stays fresh by varying its context                     | Zone, connect, watch it grow: polish this first; vary it through terrain, money and disasters        |
| Alex Jaffe, [*Cursed Problems in Game Design*](https://gdcvault.com/play/1025756/Cursed-Problems-in-Game) (GDC 2019) | Some problems are contradictions between promises to the player and cannot be optimized away        | Name the conflicting promises and give up part of one on purpose                                     |

The "30 seconds" line is often misquoted: the point is not a timer but a good core moment placed in changing
situations. Of Jaffe's talk we have read only summaries of the definition; the slides with its techniques were not
read.

## Questions for a design (lenses)

- **Experience**: what should the player feel, and which part of this change creates it?
- **Loop**: what does the player do again and again, and is that pleasant without any reward on top?
- **Choice**: is there a real decision with a trade-off, or one obviously best option?
- **Feedback**: does the player see what happened and why ([interface rules](UI_GUIDELINES.md#interface-rules))?
- **Learning**: what new pattern is there to understand, and can it be learned by trying?
- **Challenge**: does it stay between boring and overwhelming for new and experienced players?
- **Autonomy**: does it widen or narrow the ways to play? Is it optional for those who do not want it?
- **Stories**: could a player tell someone what happened in their city?
- **Beauty**: does it look and sound like the rest of its view, and stay readable?

## Game feel

- Input is answered at once (AGENTS.md section 6.3: within 100 ms); previews show the result before it is applied.
- Polish (sound, small animations) confirms an action and never delays or hides it.
- Effects respect the reduced motion and sound settings ([accessibility rules](UI_GUIDELINES.md#accessibility-rules)).

## Cursed problems we know

|                          Promises in conflict                           |                                                                                         Our choice                                                                                         |
|-------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| The classic simulation as players remember it, and new depth            | Modern mode is the default and the classic mode keeps the original; new mechanics belong to the modern mode and can be switched off one by one (AGENTS.md section 6.1 and the rules above) |
| A relaxed sandbox, and real danger                                      | The player decides: difficulty level and switchable disasters                                                                                                                              |
| A simulation deep enough to surprise, and one the player can understand | Keep the depth, explain causes (query tool and advisors, [ROADMAP.md](ROADMAP.md))                                                                                                         |
| The look players remember, and contemporary graphics                    | Two modes; modern is the default, classic one switch away                                                                                                                                  |

