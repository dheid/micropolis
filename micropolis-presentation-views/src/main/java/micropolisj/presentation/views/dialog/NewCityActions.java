package micropolisj.presentation.views.dialog;

/**
 * What the buttons of the {@link NewCityPanel} do, so that the panel takes one parameter instead of
 * a row of callbacks.
 *
 * @param onLoad called when the player wants to load a saved city instead
 * @param onSamples called when the player wants to open a sample city instead
 * @param onScenarios called when the player wants to play a scenario instead
 * @param onLeave called by the cancel (or quit) button, and when the player dismisses the window
 *     that has a cancel option
 */
public record NewCityActions(
    Runnable onLoad, Runnable onSamples, Runnable onScenarios, Runnable onLeave) {}
