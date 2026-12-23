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

/** Every way the money lesson names to stop the losses, as the player takes it. */
class MoneyWaysTest {

  static Stream<Arguments> ways() {
    return Stream.of(
            Named.<Consumer<PlayedLesson>>of(
                "raise the tax rate",
                lesson -> lesson.inBudget(city -> city.getBudget().chooseCityTax(9))),
            Named.<Consumer<PlayedLesson>>of(
                "halve police and fire funds",
                lesson ->
                    lesson.inBudget(city -> {
                      city.getBudget().fundPoliceStations(0.5);
                      city.getBudget().fundFireStations(0.5);
                    })),
            Named.<Consumer<PlayedLesson>>of(
                "bulldoze the second stations",
                lesson -> {
                  lesson.use(MicropolisTool.BULLDOZER, 68, 43, 68, 43);
                  lesson.use(MicropolisTool.BULLDOZER, 68, 54, 68, 54);
                }))
        .flatMap(way -> LongStream.rangeClosed(1, 4).mapToObj(seed -> Arguments.of(way, seed)));
  }

  @ParameterizedTest
  @MethodSource("ways")
  void balancesTheBooks(Consumer<PlayedLesson> way, long seed) {
    PlayedLesson lesson = new PlayedLesson(MoneyLesson.PREPARED, seed);
    lesson.skipTo("balance");

    way.accept(lesson);
    lesson.waitFor(8);

    assertThat(lesson.isDone()).isTrue();
  }

  @ParameterizedTest
  @MethodSource("ways")
  void closesAYearWithoutALoss(Consumer<PlayedLesson> way, long seed) {
    PlayedLesson lesson = new PlayedLesson(MoneyLesson.PREPARED, seed);
    way.accept(lesson);
    lesson.skipTo("year");

    lesson.waitFor(2 * PlayedLesson.WEEKS_A_YEAR);

    assertThat(lesson.isDone()).isTrue();
  }
}
