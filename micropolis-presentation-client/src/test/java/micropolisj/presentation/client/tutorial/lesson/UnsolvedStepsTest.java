package micropolisj.presentation.client.tutorial.lesson;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import micropolisj.presentation.client.tutorial.PreparedLesson;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * No step that the player has to solve completes on its own, however long the player reads. Left
 * out are the steps that ask for something to be built.
 */
class UnsolvedStepsTest {

  static Stream<Arguments> problems() {
    return Stream.of(
            problem(MoneyLesson.PREPARED, "balance"),
            problem(MoneyLesson.PREPARED, "year"),
            problem(SafetyLesson.PREPARED, "police"),
            problem(SafetyLesson.PREPARED, "fire"),
            problem(SmogLesson.PREPARED, "remove_coal"))
        .flatMap(List::stream);
  }

  private static List<Arguments> problem(PreparedLesson lesson, String step) {
    Named<PreparedLesson> named = Named.of(lesson.lesson().key(), lesson);
    return LongStream.rangeClosed(1, 2).mapToObj(seed -> Arguments.of(named, step, seed)).toList();
  }

  @ParameterizedTest
  @MethodSource("problems")
  void staysOpenWhileTheCityIsLeftAlone(PreparedLesson lesson, String step, long seed) {
    PlayedLesson idle = new PlayedLesson(lesson, seed);
    idle.skipTo(step);

    idle.waitFor(10 * PlayedLesson.WEEKS_A_YEAR);

    assertThat(idle.isDone()).isFalse();
  }
}
