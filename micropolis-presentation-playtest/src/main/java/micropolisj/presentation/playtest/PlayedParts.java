package micropolisj.presentation.playtest;

import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.CityStorage;
import micropolisj.gameplay.Disasters;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.simulation.Simulation;
import micropolisj.gameplay.tool.ToolTarget;
import micropolisj.gameplay.view.ZoneQuery;
import micropolisj.presentation.playtest.answer.ReportedCity;
import micropolisj.presentation.playtest.check.InspectedCity;

/** The parts of the played city that the commands act on and ask about. */
record PlayedParts(
    CityMap map,
    ToolTarget toolTarget,
    ZoneQuery zones,
    CitySettings settings,
    CityBudget budget,
    Disasters disasters,
    Simulation simulation,
    CityStorage storage,
    ReportedCity reported,
    InspectedCity inspected) {}
