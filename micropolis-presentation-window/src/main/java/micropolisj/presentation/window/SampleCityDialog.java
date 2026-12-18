package micropolisj.presentation.window;

import static micropolisj.presentation.compose.SampleCityDialogKt.chooseSampleCity;
import static micropolisj.subsystem.platform.InterfaceLook.zoomFactor;

import java.awt.Component;
import java.util.Optional;
import java.util.function.Supplier;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.presentation.client.sample.SampleCity;

/**
 * Shows the sample cities as composables in a modal dialog until the window itself is Compose; an
 * untested adapter like the other dialog hosts (AGENTS.md 5.4a).
 */
final class SampleCityDialog {

  private SampleCityDialog() {}

  /** Lets the player pick a sample city on top of {@code parent}; empty if they leave. */
  static Optional<SampleCity> choose(Component parent, Supplier<InterfaceTheme> theme) {
    return Optional.ofNullable(chooseSampleCity(parent, theme.get(), zoomFactor()));
  }
}
