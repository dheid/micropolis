package micropolisj.gameplay;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static micropolisj.testing.GamePackages.SIMULATION;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.lang.ArchRule;
import java.security.SecureRandom;
import java.time.InstantSource;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.SplittableRandom;
import java.util.Timer;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;
import micropolisj.gameplay.persistence.AtomicFile;
import org.junit.jupiter.api.Test;

/**
 * Determinism rules of the simulation, checked in every build: the same city file, seed and player
 * actions give the same city on every machine (AGENTS.md section 6.1). The golden-master tests
 * notice when results change; these rules name the call that would make them change at random.
 */
class DeterminismArchitectureTest {

  /**
   * The same city, seed and player actions must give the same city on every machine, which is what
   * replays, golden-master tests and bug reports rely on.
   */
  private static final ArchRule SIMULATION_IGNORES_THE_WALL_CLOCK =
      noClasses()
          .that()
          .resideInAPackage(SIMULATION)
          .should()
          .callMethod(System.class, "currentTimeMillis")
          .orShould()
          .callMethod(System.class, "nanoTime")
          .orShould()
          .callMethodWhere(readsTheCurrentTime())
          .orShould()
          .callConstructor(Date.class)
          .orShould()
          .dependOnClassesThat()
          .areAssignableTo(InstantSource.class)
          .because("simulated time is cityTime, counted in steps, never the time of the computer");

  /**
   * Hidden or unseeded generators make two runs of the same city differ. {@link AtomicFile} may
   * name its temporary file randomly, because the name never reaches the city.
   */
  private static final ArchRule RANDOMNESS_COMES_FROM_THE_INJECTED_GENERATOR =
      noClasses()
          .that()
          .resideInAPackage(SIMULATION)
          .and()
          .doNotBelongToAnyOf(AtomicFile.class)
          .should()
          .callMethod(Math.class, "random")
          .orShould()
          .callMethod(StrictMath.class, "random")
          .orShould()
          .callMethod(ThreadLocalRandom.class, "current")
          .orShould()
          .callMethod(RandomGenerator.class, "getDefault")
          .orShould()
          .callMethod(RandomGenerator.class, "of", String.class)
          .orShould()
          .callMethod(UUID.class, "randomUUID")
          .orShould()
          .callMethod(Collections.class, "shuffle", List.class)
          .orShould()
          .callConstructor(Random.class)
          .orShould()
          .callConstructor(SplittableRandom.class)
          .orShould()
          .dependOnClassesThat()
          .areAssignableTo(SecureRandom.class)
          .because(
              "all randomness flows from the generator given to the city, or from generators"
                  + " seeded with its numbers, so that a seed reproduces a game");

  /** Threads and timers make the order of events depend on the scheduler of the computer. */
  private static final ArchRule SIMULATION_RUNS_ON_ONE_THREAD =
      noClasses()
          .that()
          .resideInAPackage(SIMULATION)
          .should()
          .dependOnClassesThat()
          .areAssignableTo("java.lang.Thread") // by name: PMD flags any use of Thread
          .orShould()
          .dependOnClassesThat()
          .areAssignableTo(Timer.class)
          .orShould()
          .dependOnClassesThat()
          .resideInAPackage("java.util.concurrent..")
          .because(
              "the front end decides when a step runs; the simulation itself is single-threaded"
                  + " and deterministic");

  private static DescribedPredicate<JavaMethodCall> readsTheCurrentTime() {
    return describe(
        "read the current time through java.time",
        call ->
            "java.time".equals(call.getTargetOwner().getPackageName())
                && "now".equals(call.getName()));
  }

  @Test
  void simulationIgnoresTheWallClock() {
    assertThat(violationsOf(SIMULATION_IGNORES_THE_WALL_CLOCK))
        .as(SIMULATION_IGNORES_THE_WALL_CLOCK.getDescription())
        .isEmpty();
  }

  @Test
  void randomnessComesFromTheInjectedGenerator() {
    assertThat(violationsOf(RANDOMNESS_COMES_FROM_THE_INJECTED_GENERATOR))
        .as(RANDOMNESS_COMES_FROM_THE_INJECTED_GENERATOR.getDescription())
        .isEmpty();
  }

  @Test
  void simulationRunsOnOneThread() {
    assertThat(violationsOf(SIMULATION_RUNS_ON_ONE_THREAD))
        .as(SIMULATION_RUNS_ON_ONE_THREAD.getDescription())
        .isEmpty();
  }
}
