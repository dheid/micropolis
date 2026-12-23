package micropolisj.presentation.client.audio;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.maplook.light.DayPhase;

/**
 * Which piece comes next, and after how much silence: the pieces of the class of the city and of
 * all smaller ones for the time of day, those of its own class twice as often, and none that was
 * just heard. While nobody lives in the city yet, the quiet pieces of the village play, because the
 * player looks at the land and plans. The start dialog has a piece of its own, which comes back
 * after a long silence, and those of the classic mode play in turn. Without side effects.
 */
@RequiredArgsConstructor
final class MusicSelection {
  private static final int VILLAGE = 0;
  private static final int OWN_CLASS_WEIGHT = 2;

  /** From this many pieces on, the last two are left out, otherwise only the last one. */
  private static final int LARGE_PROGRAM = 4;

  private static final Duration SHORT_SILENCE_MIN = Duration.ofMinutes(1);
  private static final Duration SHORT_SILENCE_MAX = Duration.ofMinutes(2);
  private static final Duration LONG_SILENCE_MIN = Duration.ofMinutes(3);
  private static final Duration LONG_SILENCE_MAX = Duration.ofMinutes(5);

  /** A piece that ended less than this long ago only comes back after a long silence. */
  static final Duration REPEAT_WINDOW = Duration.ofMinutes(15);

  private final MusicRepertoire repertoire;

  /** The next piece, or empty if there is none for this situation. */
  Optional<NextPiece> next(
      MusicSituation situation, MusicHistory history, Instant now, MusicDraw draw) {
    Optional<String> piece =
        switch (situation.soundtrack()) {
          case SILENCE -> Optional.empty();
          case START -> history.nextInTurn(repertoire.startPieces());
          case CLASSIC -> history.nextInTurn(repertoire.classicPieces());
          case MODERN -> drawn(situation, history, draw.piece());
        };
    return piece.map(
        name -> new NextPiece(name, silenceBefore(name, history, now, draw.silence())));
  }

  private Optional<String> drawn(MusicSituation situation, MusicHistory history, double draw) {
    List<String> candidates = withoutLast(program(situation), history);
    List<String> ownClass = repertoire.pieces(cityClassOf(situation), phaseOf(situation));
    return candidates.isEmpty() ? Optional.empty() : Optional.of(pick(candidates, ownClass, draw));
  }

  private List<String> program(MusicSituation situation) {
    if (!situation.inhabited()) {
      List<String> quiet = new ArrayList<>(repertoire.pieces(VILLAGE, DayPhase.DAWN));
      quiet.addAll(repertoire.pieces(VILLAGE, DayPhase.DUSK));
      if (!quiet.isEmpty()) {
        return quiet;
      }
    }
    List<String> ofPhase = upTo(cityClassOf(situation), situation.phase());
    return ofPhase.isEmpty() ? upTo(cityClassOf(situation), phaseOf(situation)) : ofPhase;
  }

  // dawn and dusk without a piece of their own take those of the day
  private DayPhase phaseOf(MusicSituation situation) {
    DayPhase phase = situation.phase();
    boolean twilight = phase == DayPhase.DAWN || phase == DayPhase.DUSK;
    return twilight && upTo(cityClassOf(situation), phase).isEmpty() ? DayPhase.DAY : phase;
  }

  private static int cityClassOf(MusicSituation situation) {
    return situation.inhabited() ? situation.cityClass() : VILLAGE;
  }

  private List<String> upTo(int cityClass, DayPhase phase) {
    return IntStream.rangeClosed(VILLAGE, cityClass)
        .boxed()
        .flatMap(each -> repertoire.pieces(each, phase).stream())
        .toList();
  }

  private static List<String> withoutLast(List<String> program, MusicHistory history) {
    List<PlayedPiece> heard = history.pieces();
    int leftOut = program.size() >= LARGE_PROGRAM ? 2 : 1;
    List<String> last =
        heard.subList(Math.max(0, heard.size() - leftOut), heard.size()).stream()
            .map(PlayedPiece::name)
            .toList();
    List<String> others = program.stream().filter(piece -> !last.contains(piece)).toList();
    return others.isEmpty() ? program : others;
  }

  private static String pick(List<String> candidates, List<String> ownClass, double draw) {
    List<String> weighted = new ArrayList<>();
    for (String piece : candidates) {
      int weight = ownClass.contains(piece) ? OWN_CLASS_WEIGHT : 1;
      for (int i = 0; i < weight; i++) {
        weighted.add(piece);
      }
    }
    return weighted.get((int) (draw * weighted.size()));
  }

  private static Duration silenceBefore(
      String piece, MusicHistory history, Instant now, double draw) {
    Instant recently = now.minus(REPEAT_WINDOW);
    boolean repeated =
        history.pieces().stream()
            .anyMatch(each -> each.name().equals(piece) && each.endedAt().isAfter(recently));
    if (repeated) {
      return between(LONG_SILENCE_MIN, LONG_SILENCE_MAX, draw);
    }
    return history.unbroken() >= history.unbrokenLimit()
        ? between(SHORT_SILENCE_MIN, SHORT_SILENCE_MAX, draw)
        : Duration.ZERO;
  }

  private static Duration between(Duration shortest, Duration longest, double draw) {
    return shortest.plusMillis((long) (draw * longest.minus(shortest).toMillis()));
  }
}
