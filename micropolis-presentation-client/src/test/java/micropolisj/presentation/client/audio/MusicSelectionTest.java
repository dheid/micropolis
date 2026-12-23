package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import micropolisj.presentation.client.maplook.light.DayPhase;
import org.junit.jupiter.api.Test;

class MusicSelectionTest {
  private static final String DAY_PIECE = "village-day";
  private static final String SECOND_DAY_PIECE = "village-day-2";
  private static final String NIGHT_PIECE = "village-night";
  private static final String TOWN_PIECE = "town-day";
  private static final int TOWN = 1;
  private static final int CITY = 2;

  private final MusicSelection selection =
      new MusicSelection(
          MusicStage.repertoireOf(
              DAY_PIECE,
              SECOND_DAY_PIECE,
              NIGHT_PIECE,
              "village-dawn",
              "village-dusk",
              TOWN_PIECE,
              "city-day",
              "city-night"));

  @Test
  void playsThePiecesOfTheClassAndOfTheSmallerOnesWithItsOwnTwiceAsOften() {
    assertThat(
            shares(
                selection,
                new MusicSituation(TOWN, /* inhabited= */ true, DayPhase.DAY),
                history()))
        .containsOnly(
            Map.entry(DAY_PIECE, 25L),
            Map.entry(SECOND_DAY_PIECE, 25L),
            Map.entry(TOWN_PIECE, 50L));
  }

  @Test
  void playsTheQuietPiecesOfTheVillageWhileNobodyLivesInTheCity() {
    assertThat(
            shares(
                selection,
                new MusicSituation(CITY, /* inhabited= */ false, DayPhase.DAY),
                history()))
        .containsOnlyKeys("village-dawn", "village-dusk");
  }

  @Test
  void playsTheVillageByTheTimeOfDayWhileTheQuietPiecesAreMissing() {
    MusicSelection few =
        new MusicSelection(MusicStage.repertoireOf(DAY_PIECE, NIGHT_PIECE, "city-night"));

    assertThat(
            shares(
                few, new MusicSituation(CITY, /* inhabited= */ false, DayPhase.NIGHT), history()))
        .containsOnlyKeys(NIGHT_PIECE);
  }

  @Test
  void playsTheDayPiecesAtDawnWithoutPiecesOfItsOwn() {
    MusicSelection few = new MusicSelection(MusicStage.repertoireOf(DAY_PIECE));

    assertThat(
            shares(few, new MusicSituation(TOWN, /* inhabited= */ true, DayPhase.DAWN), history()))
        .containsOnlyKeys(DAY_PIECE);
  }

  @Test
  void findsNoPieceForANightWithoutPieces() {
    MusicSelection few = new MusicSelection(MusicStage.repertoireOf(DAY_PIECE));
    MusicSituation night = new MusicSituation(TOWN, /* inhabited= */ true, DayPhase.NIGHT);

    assertThat(few.next(night, history(), Instant.EPOCH, new MusicDraw(0, 0))).isEmpty();
  }

  @Test
  void leavesOutTheLastTwoPiecesOfALargeProgram() {
    MusicSituation city = new MusicSituation(CITY, /* inhabited= */ true, DayPhase.DAY);

    assertThat(shares(selection, city, history("city-day", TOWN_PIECE)))
        .containsOnlyKeys(DAY_PIECE, SECOND_DAY_PIECE);
  }

  @Test
  void leavesOutOnlyTheLastPieceOfASmallProgram() {
    MusicSituation town = new MusicSituation(TOWN, /* inhabited= */ true, DayPhase.DAY);

    assertThat(shares(selection, town, history(DAY_PIECE, TOWN_PIECE)))
        .containsOnlyKeys(DAY_PIECE, SECOND_DAY_PIECE);
  }

  @Test
  void repeatsTheOnlyPiece() {
    MusicSituation night = new MusicSituation(0, /* inhabited= */ true, DayPhase.NIGHT);

    assertThat(shares(selection, night, history(NIGHT_PIECE))).containsOnlyKeys(NIGHT_PIECE);
  }

  private static Map<String, Long> shares(
      MusicSelection from, MusicSituation situation, MusicHistory history) {
    return IntStream.range(0, 100)
        .mapToObj(i -> new MusicDraw(i / 100.0, 0))
        .map(draw -> from.next(situation, history, Instant.EPOCH, draw).orElseThrow().name())
        .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
  }

  private static MusicHistory history(String... pieces) {
    return new MusicHistory(
        List.of(pieces).stream().map(name -> new PlayedPiece(name, Instant.EPOCH)).toList(), 0, 2);
  }
}
