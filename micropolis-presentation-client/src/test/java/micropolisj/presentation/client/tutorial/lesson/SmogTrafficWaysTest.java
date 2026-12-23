package micropolisj.presentation.client.tutorial.lesson;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.function.Consumer;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Every way the lesson names to take the traffic off the road between homes and industry. */
class SmogTrafficWaysTest {

  static Stream<Arguments> ways() {
    return Stream.of(
            Named.<Consumer<PlayedLesson>>of(
                "a second road", lesson -> lesson.use(MicropolisTool.ROADS, 51, 48, 60, 48)),
            Named.<Consumer<PlayedLesson>>of(
                "a wide road",
                lesson -> {
                  for (int x = 52; x <= 59; x++) {
                    lesson.use(MicropolisTool.BULLDOZER, x, 50, x, 50);
                  }
                  lesson.use(MicropolisTool.WIDE_ROADS, 52, 50, 59, 50);
                }),
            Named.<Consumer<PlayedLesson>>of(
                "a railway with stations",
                lesson -> {
                  lesson.use(MicropolisTool.TRAIN_STATION, 46, 42, 46, 42);
                  lesson.use(MicropolisTool.TRAIN_STATION, 62, 42, 62, 42);
                  lesson.use(MicropolisTool.RAIL, 48, 42, 60, 42);
                }))
        .flatMap(way -> LongStream.rangeClosed(1, 6).mapToObj(seed -> Arguments.of(way, seed)));
  }

  @ParameterizedTest
  @MethodSource("ways")
  void relievesTheRoad(Consumer<PlayedLesson> way, long seed) {
    PlayedLesson lesson = new PlayedLesson(SmogLesson.PREPARED, seed);
    lesson.skipTo("relieve");

    way.accept(lesson);
    lesson.waitFor(2 * PlayedLesson.WEEKS_A_YEAR);

    assertThat(lesson.isDone()).isTrue();
  }
}
