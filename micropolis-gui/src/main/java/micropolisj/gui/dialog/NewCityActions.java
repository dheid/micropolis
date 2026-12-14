package micropolisj.gui.dialog;

import java.util.function.Consumer;
import micropolisj.engine.Micropolis;

/**
 * What the buttons of the {@link NewCityPanel} do, so that the panel takes one parameter instead of
 * a row of callbacks.
 *
 * @param onPlay receives the chosen map, with game level and starting funds applied
 * @param onLoad called when the player wants to load a saved city instead
 * @param onSamples called when the player wants to open a sample city instead
 * @param onScenarios called when the player wants to play a scenario instead
 * @param onLeave called by the cancel (or quit) button, and when the player dismisses the window
 *     that has a cancel option
 */
public record NewCityActions(
    Consumer<Micropolis> onPlay,
    Runnable onLoad,
    Runnable onSamples,
    Runnable onScenarios,
    Runnable onLeave) {}
