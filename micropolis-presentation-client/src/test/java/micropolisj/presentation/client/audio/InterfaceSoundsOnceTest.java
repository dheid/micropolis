package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** One action of the player makes one sound. */
class InterfaceSoundsOnceTest {
  private final InterfaceSoundsFixture fixture = new InterfaceSoundsFixture();
  private final InterfaceSounds sounds = fixture.getSounds();

  @Test
  void letsAClosingDialogBeHeardInPlaceOfTheButton() {
    sounds.click(sounds::dialogClosed);

    assertThat(fixture.played()).containsExactly("modern/ui-dialog-close");
  }

  @Test
  void letsAnOpeningDialogBeHeardInPlaceOfTheMenuEntry() {
    sounds.click(sounds::dialogOpened);

    assertThat(fixture.played()).containsExactly("modern/ui-dialog-open");
  }

  @Test
  void letsASpokenNameBeHeardInPlaceOfTheClick() {
    sounds.click(() -> fixture.getCity().playTool(MicropolisTool.FIRE));

    assertThat(fixture.played()).containsExactly("modern/tool-fire");
  }

  @Test
  void isHeardOnceWhereADialogMakesWayForAnother() {
    sounds.dialogClosed();
    sounds.dialogOpened();

    assertThat(fixture.played()).containsExactly("modern/ui-dialog-close");
  }

  @Test
  void clicksAgainAtTheNextAction() {
    sounds.click(sounds::dialogOpened);
    fixture.later();
    sounds.click(() -> {});

    assertThat(fixture.played()).containsExactly("modern/ui-dialog-open", "modern/ui-click");
  }

  @Test
  void doesNotStackFastClicks() {
    sounds.click(() -> {});
    sounds.click(() -> {});

    assertThat(fixture.played()).containsExactly("modern/ui-click");
  }
}
