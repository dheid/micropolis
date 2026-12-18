package micropolisj.presentation.client.newcity;

import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;

/**
 * What the buttons of the new city window do, so that the window takes one parameter instead of a
 * row of callbacks.
 *
 * @param onLoad called when the player wants to load a saved city instead
 * @param onSamples called when the player wants to open a sample city instead
 * @param onScenarios called when the player wants to play a scenario instead
 * @param onSettings called when the player wants to change the settings first; completes once the
 *     settings are closed
 * @param onLeave called by the cancel button, by Esc and when the window is closed, if the window
 *     was opened from a running game
 */
public record NewCityActions(
    Runnable onLoad,
    Runnable onSamples,
    Runnable onScenarios,
    Supplier<CompletionStage<?>> onSettings,
    Runnable onLeave) {}
