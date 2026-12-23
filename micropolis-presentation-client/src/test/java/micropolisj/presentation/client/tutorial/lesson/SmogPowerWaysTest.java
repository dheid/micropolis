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

/** Every way the lesson names to get power without smoke at the homes. */
class SmogPowerWaysTest {

  static Stream<Arguments> ways() {
    return Stream.of(
            Named.<Consumer<PlayedLesson>>of(
                "solar", lesson -> plant(lesson, MicropolisTool.SOLAR, 74, 72)),
            Named.<Consumer<PlayedLesson>>of(
                "nuclear", lesson -> plant(lesson, MicropolisTool.NUCLEAR, 80, 78)),
            Named.<Consumer<PlayedLesson>>of(
                "coal far away", lesson -> plant(lesson, MicropolisTool.POWERPLANT, 80, 78)))
        .flatMap(way -> LongStream.rangeClosed(1, 4).mapToObj(seed -> Arguments.of(way, seed)));
  }

  private static void plant(PlayedLesson lesson, MicropolisTool tool, int column, int wireEnd) {
    lesson.use(tool, column, 44, column, 44);
    lesson.use(MicropolisTool.WIRE, 63, 44, wireEnd, 44);
  }

  @ParameterizedTest
  @MethodSource("ways")
  void countsAsPowerWithoutSmokeAtTheHomes(Consumer<PlayedLesson> way, long seed) {
    PlayedLesson lesson = new PlayedLesson(SmogLesson.PREPARED, seed);
    lesson.skipTo("clean_power");

    way.accept(lesson);
    lesson.waitFor(1);

    assertThat(lesson.isDone()).isTrue();
  }

  @ParameterizedTest
  @MethodSource("ways")
  void clearsTheAirOnceTheOldPlantsAreGone(Consumer<PlayedLesson> way, long seed) {
    PlayedLesson lesson = new PlayedLesson(SmogLesson.PREPARED, seed);
    lesson.skipTo("remove_coal");

    way.accept(lesson);
    lesson.use(MicropolisTool.BULLDOZER, 35, 46, 35, 46);
    lesson.use(MicropolisTool.BULLDOZER, 42, 41, 42, 41);
    lesson.waitFor(12);

    assertThat(lesson.isDone()).isTrue();
  }
}
