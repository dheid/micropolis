package micropolisj.presentation.client.tutorial.lesson;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import micropolisj.gameplay.City;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Every way the safety lesson names to stop crime and to guard against fire. */
class SafetyWaysTest {

  static Stream<Arguments> policeWays() {
    return seeded(
        List.of(
            Named.of("fund the police", lesson -> lesson.inBudget(SafetyWaysTest::fundPolice)),
            Named.of(
                "build a police station west of the homes",
                lesson -> {
                  lesson.use(MicropolisTool.POLICE, 42, 46, 42, 46);
                  lesson.use(MicropolisTool.WIRE, 42, 48, 42, 48);
                }),
            Named.of(
                "build a police station east of the homes",
                lesson -> lesson.use(MicropolisTool.POLICE, 59, 47, 59, 47))));
  }

  static Stream<Arguments> fireWays() {
    return seeded(
        List.of(
            Named.of("fund the fire stations", lesson -> lesson.inBudget(SafetyWaysTest::fundFire)),
            Named.of(
                "build a fire station near the homes",
                lesson -> {
                  lesson.use(MicropolisTool.FIRE, 42, 52, 42, 52);
                  lesson.use(MicropolisTool.WIRE, 42, 50, 42, 50);
                })));
  }

  private static Stream<Arguments> seeded(List<Named<Consumer<PlayedLesson>>> ways) {
    return ways.stream()
        .flatMap(way -> LongStream.rangeClosed(1, 8).mapToObj(seed -> Arguments.of(way, seed)));
  }

  private static void fundPolice(City city) {
    city.getBudget().fundPoliceStations(1);
  }

  private static void fundFire(City city) {
    city.getBudget().fundFireStations(1);
  }

  @ParameterizedTest
  @MethodSource("policeWays")
  void stopsTheCrime(Consumer<PlayedLesson> way, long seed) {
    PlayedLesson lesson = new PlayedLesson(SafetyLesson.PREPARED, seed);
    lesson.skipTo("police");

    way.accept(lesson);
    lesson.waitFor(12);

    assertThat(lesson.isDone()).isTrue();
  }

  @ParameterizedTest
  @MethodSource("fireWays")
  void coversEveryHomeAgainstFire(Consumer<PlayedLesson> way, long seed) {
    PlayedLesson lesson = new PlayedLesson(SafetyLesson.PREPARED, seed);
    lesson.skipTo("fire");

    way.accept(lesson);
    lesson.waitFor(12);

    assertThat(lesson.isDone()).isTrue();
  }
}
