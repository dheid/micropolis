package micropolisj.presentation.playtest.verify;

import micropolisj.gameplay.tool.MicropolisTool;

/**
 * One stroke of the town, from ({@code x}, {@code y}) to ({@code endX}, {@code endY}) in a year.
 */
record TownStroke(int year, MicropolisTool tool, int x, int y, int endX, int endY) {}
