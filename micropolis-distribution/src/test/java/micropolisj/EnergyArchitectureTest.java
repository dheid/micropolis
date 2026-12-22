package micropolisj;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaCall;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.lang.ArchRule;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Periodic work goes through the injected {@code Scheduler}, so that the idle pause can stop it and
 * tests can see it (AGENTS.md 6.8): nothing wakes the CPU behind its back.
 */
class EnergyArchitectureTest {

  /** Classes whose own timers the {@code Scheduler} does not cover, each with its reason. */
  private static final Set<String> MAY_WAIT_ON_THEIR_OWN =
      Set.of(
          // The one timer behind Scheduler: it waits with delay() for the next due task.
          "micropolisj.presentation.compose.timing.EventThreadScheduler",
          // One-shot delay that ends the highlight of the pointed-at zone, no repetition.
          "micropolisj.presentation.compose.sidepanel.SidePanelScreen",
          // Three one-shot delays after a dialog was sized, which catch a late title bar.
          "micropolisj.presentation.compose.dialog.KeepFitted",
          // Frame callback that runs only when the small map has a new picture to draw.
          "micropolisj.presentation.compose.minimap.MiniMapPicture",
          // Frame loop that runs only while the cars are shown: modern look, game running.
          "micropolisj.presentation.compose.effect.Traffic",
          // Frame loop that runs only while there are particles and they are told to move.
          "micropolisj.presentation.compose.effect.ParticleLayer",
          // Frame loop that runs only for the 600 ms of a shock wave after an explosion.
          "micropolisj.presentation.compose.effect.ShockWaveLoop",
          // Frame loop that runs only for the 4 seconds of the fireworks.
          "micropolisj.presentation.compose.effect.FireworksLayer",
          // Frame loop that runs only while a sprite glides from its last position to the new one.
          "micropolisj.presentation.compose.effect.SpriteGlideLoop",
          // Frame loop of 15 frames a second, only while a fire lights the view and the game runs.
          "micropolisj.presentation.compose.motion.FireClock",
          // Sleeps through the 7 seconds between two glints and asks for 20 frames a second only
          // while a glint runs over a solar power plant in view and the game runs.
          "micropolisj.presentation.compose.motion.PanelGlintClock",
          // Frame loop of 12 frames a second of the stage lights, only at night while a powered
          // open-air stage is in view, the game runs and motion is not reduced.
          "micropolisj.presentation.compose.motion.StageLightClock",
          // Frame loop of 10 frames a second of the water mirror and the glitter, only while their
          // water is
          // in view and the game runs.
          "micropolisj.presentation.compose.effect.LoopClock",
          // Two frames that let the first window lay itself out, once at the start.
          "micropolisj.presentation.compose.window.GameApplication",
          // Frame loop that runs only from the request of a zoom or key step until the view glides
          // to its target, 180 ms.
          "micropolisj.presentation.compose.motion.ViewGlideLoop",
          // Frame loop of 30 frames a second that runs only for the 400 ms after a building got
          // power at night, while the game runs and motion is not reduced.
          "micropolisj.presentation.compose.light.WindowFlickerClock",
          // Step of ten a second that moves the view over the title city by 0.5 tiles a second,
          // only while the dialog is open, the window is in front and motion is not reduced, the
          // battery not saved and a GPU draws (TitleDrift); a still picture schedules nothing.
          "micropolisj.presentation.compose.title.TitleBackdrop",
          // Frame loop that runs only on the way of the colors of the map to a new mood (about 13
          // seconds at most), while the game runs and motion is not reduced; otherwise the mood is
          // set at once.
          "micropolisj.presentation.compose.effect.ColorGradeLoop",
          // Two frames, only when a picture of the window is taken, so that it draws without the
          // GPU
          // first.
          "micropolisj.presentation.compose.window.WindowPicture");

  private static final ArchRule NO_TIMER_BEHIND_THE_SCHEDULER =
      noClasses()
          .should()
          .dependOnClassesThat()
          .haveFullyQualifiedName("java.util.Timer")
          .orShould()
          .dependOnClassesThat()
          .haveFullyQualifiedName("java.util.concurrent.ScheduledExecutorService")
          .orShould()
          .callMethodWhere(startsAScheduledExecutorOrSleeps())
          .because("periodic work goes through the Scheduler, which the idle pause can stop");

  private static final ArchRule ONLY_THE_LISTED_CLASSES_WAIT_FOR_TIME_IN_COMPOSE =
      noClasses()
          .that()
          .resideInAPackage("micropolisj.presentation.compose..")
          .and(DescribedPredicate.not(isListed()))
          .should()
          .callMethodWhere(waitsForTimeInCompose())
          .because("a delay or frame loop in a composable wakes the CPU behind the Scheduler");

  private static DescribedPredicate<JavaClass> isListed() {
    return describe("listed with a reason", c -> MAY_WAIT_ON_THEIR_OWN.contains(sourceClassOf(c)));
  }

  /** The class of the source file: the generated lambda classes and the {@code Kt} suffix go. */
  private static String sourceClassOf(JavaClass javaClass) {
    String name = javaClass.getName();
    int lambda = name.indexOf('$');
    String outer = lambda < 0 ? name : name.substring(0, lambda);
    return outer.endsWith("Kt") ? outer.substring(0, outer.length() - 2) : outer;
  }

  private static DescribedPredicate<JavaMethodCall> startsAScheduledExecutorOrSleeps() {
    return describe(
        "start a scheduled executor or sleep",
        call ->
            isCallOf(call, "java.lang.Thread", "sleep")
                || ("java.util.concurrent.Executors".equals(call.getTargetOwner().getName())
                    && call.getName().contains("Scheduled")));
  }

  private static DescribedPredicate<JavaMethodCall> waitsForTimeInCompose() {
    return describe(
        "wait for time with delay, a frame callback or an infinite transition",
        call ->
            isCallOf(call, "kotlinx.coroutines.DelayKt", "delay")
                || isCallOf(
                    call, "androidx.compose.runtime.MonotonicFrameClockKt", "withFrameNanos")
                || isCallOf(
                    call, "androidx.compose.runtime.MonotonicFrameClockKt", "withFrameMillis")
                || isCallOf(
                    call,
                    "androidx.compose.animation.core.InfiniteTransitionKt",
                    "rememberInfiniteTransition"));
  }

  private static boolean isCallOf(JavaCall<?> call, String owner, String name) {
    return call.getTargetOwner().getName().equals(owner) && call.getName().equals(name);
  }

  @Test
  void noClassStartsATimerBehindTheScheduler() {
    assertThat(violationsOf(NO_TIMER_BEHIND_THE_SCHEDULER))
        .as(NO_TIMER_BEHIND_THE_SCHEDULER.getDescription())
        .isEmpty();
  }

  @Test
  void onlyTheListedComposeClassesWaitForTime() {
    assertThat(violationsOf(ONLY_THE_LISTED_CLASSES_WAIT_FOR_TIME_IN_COMPOSE))
        .as(ONLY_THE_LISTED_CLASSES_WAIT_FOR_TIME_IN_COMPOSE.getDescription())
        .isEmpty();
  }
}
