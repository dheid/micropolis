package micropolisj.presentation.playtest;

import micropolisj.engine.CityMap;
import micropolisj.engine.CitySettings;
import micropolisj.engine.CityStorage;
import micropolisj.engine.Disasters;
import micropolisj.engine.economy.CityBudget;
import micropolisj.engine.simulation.Simulation;
import micropolisj.engine.tool.ToolTarget;
import micropolisj.engine.view.ZoneQuery;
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
