package micropolisj.presentation.client.report;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.IntStream;
import micropolisj.presentation.client.notification.MessageKind;
import micropolisj.presentation.client.notification.MessageLine;
import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.Test;

class ReportEvidenceTest {

  private static final SystemFacts SYSTEM = new SystemFacts("snap", "wayland", "1 of 2 MB");

  private final AtomicReference<Instant> now = new AtomicReference<>(Instant.EPOCH);
  private final SessionRecord session = new SessionRecord(now::get);

  private ReportEvidence evidence(String trace, List<MessageLine> messages) {
    return ReportEvidence.gather(
        trace,
        session,
        new GameState("window 800 x 600", GameOptions.defaults(), "week 3", messages),
        SYSTEM);
  }

  @Test
  void describesTheComputerAndTheCity() {
    assertThat(evidence("", List.of()).details())
        .contains(
            "Installed as: snap\n",
            "Desktop: wayland\n",
            "Display: window 800 x 600\n",
            "Memory: 1 of 2 MB\n",
            "City: week 3\n");
  }

  @Test
  void tellsHowLongTheGameHasBeenRunning() {
    now.set(Instant.EPOCH.plus(Duration.ofMinutes(90)));

    assertThat(evidence("", List.of()).details()).contains("Running for: 90 min\n");
  }

  @Test
  void listsTheSettings() {
    assertThat(evidence("", List.of()).details())
        .contains(
            "Settings: sound=true, toolSounds=false, interfaceSounds=true, effectsVolume=80, ambience=true, ambienceVolume=80, music=true, ");
  }

  @Test
  void tellsOnlyTheLastMessages() {
    List<MessageLine> messages =
        IntStream.range(0, 12)
            .mapToObj(i -> new MessageLine("message " + i, 1, MessageKind.ADVICE, "1900", null))
            .toList();

    assertThat(evidence("", messages).details())
        .contains("Last messages: 1900 message 2; ")
        .endsWith("1900 message 11");
  }

  @Test
  void tellsWhatThePlayerDid() {
    session.getActions().note("ROADS at 1,2: SUCCESS");

    assertThat(evidence("", List.of()).actions()).isEqualTo("ROADS at 1,2: SUCCESS");
  }

  @Test
  void showsTheLogWithoutAnError() {
    session.getLog().note("WARNING: slow");

    assertThat(evidence("", List.of()).logs()).isEqualTo("WARNING: slow");
  }

  @Test
  void showsAnErrorOnceThatIsAlsoInTheLog() {
    session.getLog().note("SEVERE: Unexpected error\nboom\n\tat a\n");

    assertThat(evidence("boom\n\tat a\n", List.of()).logs())
        .containsOnlyOnce("boom")
        .contains("SEVERE: Unexpected error\n(the error above)");
  }

  @Test
  void showsTheErrorAloneWithoutALog() {
    assertThat(evidence("boom", List.of()).logs()).isEqualTo("boom");
  }
}
