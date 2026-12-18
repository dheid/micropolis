package micropolisj.presentation.client.setting;

import static java.util.concurrent.CompletableFuture.completedStage;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

final class LastCityTest {
  private static final String PATH = "/cities/Dakota.cty";
  private static final String ASK = "ask";

  private final UserSettings settings = new UserSettings(new FakePreferenceStore());
  private final List<File> opened = new ArrayList<>();
  private final List<String> asked = new ArrayList<>();

  private LastCity lastCity(boolean openSucceeds) {
    return new LastCity(
        settings,
        file -> {
          opened.add(file);
          return completedStage(openSucceeds);
        });
  }

  @Test
  void hasNoNameWithoutRecentCity() {
    assertThat(lastCity(true).name()).isEmpty();
  }

  @Test
  void hasNameOfMostRecentCity() {
    settings.addRecentCity(PATH);
    assertThat(lastCity(true).name()).isPresent();
  }

  @Test
  void doesNotOpenWithoutRecentCity() {
    assertThat(lastCity(true).open()).isCompletedWithValue(false);
  }

  @Test
  void opensMostRecentCity() {
    settings.addRecentCity(PATH);
    lastCity(true).open();
    assertThat(opened).containsExactly(new File(PATH));
  }

  @Test
  void reportsFailedOpen() {
    settings.addRecentCity(PATH);
    assertThat(lastCity(false).open()).isCompletedWithValue(false);
  }

  @Test
  void resumesWithoutAskingWhenOptionIsOnAndCityOpens() {
    settings.addRecentCity(PATH);
    settings.setOptions(settings.getOptions().withResumeLastCity(true));
    lastCity(true).resumeOr(() -> asked.add(ASK));
    assertThat(asked).isEmpty();
  }

  @Test
  void asksWhenOptionIsOff() {
    settings.addRecentCity(PATH);
    settings.setOptions(settings.getOptions().withResumeLastCity(false));
    lastCity(true).resumeOr(() -> asked.add(ASK));
    assertThat(asked).containsExactly(ASK);
  }

  @Test
  void asksWhenCityCannotBeOpened() {
    settings.addRecentCity(PATH);
    settings.setOptions(settings.getOptions().withResumeLastCity(true));
    lastCity(false).resumeOr(() -> asked.add(ASK));
    assertThat(asked).containsExactly(ASK);
  }
}
