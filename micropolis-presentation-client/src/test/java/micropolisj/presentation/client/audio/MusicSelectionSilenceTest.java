package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import micropolisj.presentation.client.maplook.light.DayPhase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MusicSelectionSilenceTest {
  private static final Instant NOW = Instant.EPOCH.plus(Duration.ofHours(1));
  private static final MusicSituation VILLAGE =
      new MusicSituation(0, /* inhabited= */ true, DayPhase.DAY);

  private final MusicSelection selection =
      new MusicSelection(MusicStage.repertoireOf("village-day"));

  @ParameterizedTest
  @CsvSource({"1, 2, 0", "2, 2, 90", "2, 3, 0", "3, 3, 90"})
  void isSilentAfterTwoOrThreePieces(int unbroken, int limit, int seconds) {
    MusicHistory history = new MusicHistory(List.of(), unbroken, limit);

    assertThat(silenceAfter(history)).isEqualTo(Duration.ofSeconds(seconds));
  }

  @ParameterizedTest
  @CsvSource({"14, 240", "16, 0"})
  void isSilentLongBeforeAPieceThatEndedLately(int minutesAgo, int seconds) {
    PlayedPiece heard = new PlayedPiece("village-day", NOW.minus(Duration.ofMinutes(minutesAgo)));

    assertThat(silenceAfter(new MusicHistory(List.of(heard), 0, 2)))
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
