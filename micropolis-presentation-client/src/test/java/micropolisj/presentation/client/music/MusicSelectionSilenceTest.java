package micropolisj.presentation.client.music;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import micropolisj.presentation.client.maplook.light.DayPhase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MusicSelectionSilenceTest {
  private static final String PIECE = "village-day";
  private static final Instant NOW = Instant.EPOCH.plus(Duration.ofHours(1));
  private static final MusicSituation VILLAGE =
      new MusicSituation(0, /* inhabited= */ true, DayPhase.DAY);

  private final MusicSelection selection = new MusicSelection(MusicStage.repertoireOf(PIECE));

  @Test
  void pausesBrieflyBeforeAnotherPieceHoweverLatelyItWasHeard() {
    MusicSelection two = new MusicSelection(MusicStage.repertoireOf(PIECE, "village-day-2"));
    MusicHistory history =
        new MusicHistory(
            List.of(
                new PlayedPiece(PIECE, NOW.minus(Duration.ofMinutes(5))),
                new PlayedPiece("village-day-2", NOW)));

    assertThat(two.next(VILLAGE, history, NOW, new MusicDraw(0, 0.5)))
        .contains(new NextPiece(PIECE, Duration.ofSeconds(8)));
  }

  @ParameterizedTest
  @CsvSource({"14, 240", "16, 8"})
  void isSilentLongBeforeAPieceThatEndedLately(int minutesAgo, int seconds) {
    PlayedPiece heard = new PlayedPiece(PIECE, NOW.minus(Duration.ofMinutes(minutesAgo)));

    assertThat(silenceAfter(new MusicHistory(List.of(heard))))
        .isEqualTo(Duration.ofSeconds(seconds));
  }

  @Test
  void remembersEachPieceOnceWithTheLatestLast() {
    MusicMemory memory = new MusicMemory();
    memory.ended("a", Instant.EPOCH);
    memory.ended("b", Instant.EPOCH);
    memory.ended("c", NOW);
    memory.ended("a", NOW);

    assertThat(memory.history().pieces())
        .extracting(PlayedPiece::name)
        .containsExactly("b", "c", "a");
  }

  private Duration silenceAfter(MusicHistory history) {
    return selection.next(VILLAGE, history, NOW, new MusicDraw(0, 0.5)).orElseThrow().silence();
  }
}
