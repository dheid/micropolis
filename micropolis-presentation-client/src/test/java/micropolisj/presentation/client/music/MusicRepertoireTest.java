package micropolisj.presentation.client.music;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import micropolisj.presentation.client.maplook.light.DayPhase;
import org.junit.jupiter.api.Test;

class MusicRepertoireTest {
  private static final int VILLAGE = 0;
  private static final int METROPOLIS = 4;

  @Test
  void asksForEveryPieceOnce() {
    List<String> asked = new ArrayList<>();

    new MusicRepertoire(name -> {
      asked.add(name);
      return Optional.empty();
    });

    assertThat(asked)
        .hasSize(55)
        .doesNotHaveDuplicates()
        .contains(
            "village-dawn",
            "village-day-2",
            "megalopolis-night-2",
            "start",
            "classic-3",
            "disaster-fire");
  }

  @Test
  void leavesOutAMissingPiece() {
    MusicRepertoire repertoire = MusicStage.repertoireOf("village-day-2");

    assertThat(repertoire.pieces(VILLAGE, DayPhase.DAY)).containsExactly("village-day-2");
  }

  @Test
  void findsThePiecesInTheMusicFolderOfTheClassPath() {
    assertThat(MusicRepertoire.ofGame().pieces(METROPOLIS, DayPhase.NIGHT))
        .contains("metropolis-night");
  }
}
