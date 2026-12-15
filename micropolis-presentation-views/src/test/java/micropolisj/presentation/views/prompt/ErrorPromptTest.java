package micropolisj.presentation.views.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Container;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.stream.Stream;
import javax.swing.AbstractButton;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import micropolisj.presentation.client.prompt.ErrorChoice;
import org.junit.jupiter.api.Test;

class ErrorPromptTest {

  private static final ResourceBundle ENGLISH =
      ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH);

  private final ErrorPrompt unexpected = ErrorPrompt.unexpected(ENGLISH, "Oops", "the trace");

  private static Stream<Component> components(Object message) {
    return Stream.of((Object[]) message)
        .map(Component.class::cast)
        .flatMap(ErrorPromptTest::withChildren);
  }

  private static Stream<Component> withChildren(Component component) {
    return component instanceof Container container
        ? Stream.concat(
            Stream.of(component),
            Stream.of(container.getComponents()).flatMap(ErrorPromptTest::withChildren))
        : Stream.of(component);
  }

  private static <T> T find(ButtonDialog dialog, Class<T> type) {
    return components(dialog.getPane().getMessage())
        .filter(type::isInstance)
        .map(type::cast)
        .findFirst()
        .orElseThrow();
  }

  @Test
  void offersToQuitOrClose() {
    assertThat(unexpected.dialog().getButtons())
        .extracting(AbstractButton::getText)
        .containsExactly("Quit", "Close");
  }

  @Test
  void makesCloseTheDefault() {
    assertThat(unexpected.dialog().getPrimary().getText()).isEqualTo("Close");
  }

  @Test
  void hidesTheDetailsAtFirst() {
    assertThat(find(unexpected.dialog(), JScrollPane.class).isVisible()).isFalse();
  }

  @Test
  void showsTheDetailsInTheSameDialog() {
    ButtonDialog dialog = unexpected.dialog();
    find(dialog, JToggleButton.class).doClick();

    assertThat(find(dialog, JScrollPane.class).isVisible()).isTrue();
  }

  @Test
  void quitsAfterTheQuitButton() {
    ButtonDialog dialog = unexpected.dialog();
    dialog.getButtons().get(0).doClick(0);

    assertThat(unexpected.choice(dialog)).isEqualTo(ErrorChoice.SHUT_DOWN);
  }

  @Test
  void keepsPlayingWhenTheDialogIsClosed() {
    assertThat(unexpected.choice(unexpected.dialog())).isEqualTo(ErrorChoice.CLOSE);
  }

  @Test
  void namesTheButtonOfAPlainError() {
    assertThat(ErrorPrompt.plain(ENGLISH, "No file").dialog().getButtons())
        .extracting(AbstractButton::getText)
        .containsExactly("Close");
  }
}
