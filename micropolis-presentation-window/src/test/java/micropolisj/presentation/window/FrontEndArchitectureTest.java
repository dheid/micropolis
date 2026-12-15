package micropolisj.presentation.window;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.assignableTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.equivalentTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static micropolisj.testing.GamePackages.FRONT_END;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.lang.ArchRule;
import java.awt.Desktop;
import java.time.InstantSource;
import java.util.Set;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import org.junit.jupiter.api.Test;

/**
 * Architecture rules of the front end, checked in every build. The environment (prompts, sound,
 * preferences, desktop, clock, timers) is reached only through small adapters behind interfaces, so
 * that all other front end logic runs in headless tests with fakes (AGENTS.md section 5.4a). To add
 * an adapter, name it in the matching rule.
 */
class FrontEndArchitectureTest {

  /** Methods of java.time and System that read the clock of the computer. */
  private static final Set<String> SYSTEM_CLOCK_METHODS =
      Set.of("now", "system", "systemUTC", "systemDefaultZone", "currentTimeMillis", "nanoTime");

  /** Modal dialogs block headless tests; logic asks the player through {@code UserPrompts}. */
  private static final ArchRule ONLY_PROMPT_ADAPTERS_OPEN_DIALOG_BOXES =
      onlyAdaptersUse(
          "dialog boxes",
          assignableTo(JOptionPane.class).or(assignableTo(JFileChooser.class)),
          "micropolisj.presentation.window.SwingUserPrompts",
          "micropolisj.presentation.views.prompt.ConfirmationPrompt",
          "micropolisj.presentation.views.prompt.ButtonDialog",
          "micropolisj.presentation.views.prompt.CityChooser");

  /** Tests run without a sound card; logic plays sounds through {@code SoundOutput}. */
  private static final ArchRule ONLY_THE_SOUND_ADAPTER_PLAYS_SOUND =
      onlyAdaptersUse(
          "the sound system",
          resideInAPackage("javax.sound.."),
          "micropolisj.subsystem.audio.ClipSoundOutput");

  /** Tests must not change the settings of the player; logic uses {@code PreferenceStore}. */
  private static final ArchRule ONLY_THE_PREFERENCE_ADAPTERS_TOUCH_PREFERENCES =
      onlyAdaptersUse(
          "the preferences of the system",
          resideInAPackage("java.util.prefs.."),
          "micropolisj.presentation.client.setting.JavaPreferenceStore",
          "micropolisj.presentation.client.setting.UserSettings");

  /** Tests must not open a browser; logic opens links through {@code Browser}. */
  private static final ArchRule ONLY_THE_BROWSER_ADAPTER_USES_THE_DESKTOP =
      onlyAdaptersUse(
          "the desktop",
          equivalentTo(Desktop.class),
          "micropolisj.subsystem.platform.DesktopBrowser");

  /** Swing timers need the event thread; logic schedules work through {@code Scheduler}. */
  private static final ArchRule ONLY_THE_SCHEDULER_ADAPTER_STARTS_TIMERS =
      onlyAdaptersUse(
          "Swing timers",
          equivalentTo(Timer.class),
          "micropolisj.subsystem.platform.SwingScheduler");

  /**
   * Logic that reads the clock itself cannot be tested without waiting; {@link MainWindow} wires
   * the system clock as an {@link InstantSource} into the classes that need the time.
   */
  private static final ArchRule ONLY_THE_MAIN_WINDOW_READS_THE_SYSTEM_CLOCK =
      noClasses()
          .that()
          .resideInAnyPackage(FRONT_END.toArray(String[]::new))
          .and()
          .doNotBelongToAnyOf(MainWindow.class)
          .should()
          .callMethodWhere(readsTheSystemClock())
          .because("time is passed in as an InstantSource, so that tests can set it");

  /** Dialogs are recognizable by name, so that their thin wiring code is easy to find. */
  private static final ArchRule DIALOGS_ARE_NAMED_AS_SUCH =
      classes()
          .that()
          .areAssignableTo(JDialog.class)
          .should()
          .haveSimpleNameEndingWith("Dialog")
          .because("window classes only wire; their logic lives in testable panels and classes");

  /** Windows are recognizable by name, so that their thin wiring code is easy to find. */
  private static final ArchRule WINDOWS_ARE_NAMED_AS_SUCH =
      classes()
          .that()
          .areAssignableTo(JFrame.class)
          .should()
          .haveSimpleNameEndingWith("Window")
          .because("window classes only wire; their logic lives in testable panels and classes");

  private static ArchRule onlyAdaptersUse(
      String environment, DescribedPredicate<? super JavaClass> api, String... adapters) {
    // by name, because most adapters are hidden in their packages; nested classes count too
    Set<String> names = Set.of(adapters);
    return noClasses()
        .that()
        .resideInAnyPackage(FRONT_END.toArray(String[]::new))
        .and(
            not(
                describe(
                    "belong to any of " + names,
                    javaClass -> names.contains(javaClass.getName().split("\\$", 2)[0]))))
        .should()
        .dependOnClassesThat(api)
        .because(
            "only adapters behind small interfaces may use "
                + environment
                + ", so that the rest of the front end runs in headless tests with fakes");
  }

  private static DescribedPredicate<JavaMethodCall> readsTheSystemClock() {
    return describe(
        "read the system clock",
        call ->
            SYSTEM_CLOCK_METHODS.contains(call.getName())
                && ("java.time".equals(call.getTargetOwner().getPackageName())
                    || call.getTargetOwner().isEquivalentTo(System.class)));
  }

  @Test
  void onlyPromptAdaptersOpenDialogBoxes() {
    assertThat(violationsOf(ONLY_PROMPT_ADAPTERS_OPEN_DIALOG_BOXES))
        .as(ONLY_PROMPT_ADAPTERS_OPEN_DIALOG_BOXES.getDescription())
        .isEmpty();
  }

  @Test
  void onlyTheSoundAdapterPlaysSound() {
    assertThat(violationsOf(ONLY_THE_SOUND_ADAPTER_PLAYS_SOUND))
        .as(ONLY_THE_SOUND_ADAPTER_PLAYS_SOUND.getDescription())
        .isEmpty();
  }

  @Test
  void onlyThePreferenceAdaptersTouchPreferences() {
    assertThat(violationsOf(ONLY_THE_PREFERENCE_ADAPTERS_TOUCH_PREFERENCES))
        .as(ONLY_THE_PREFERENCE_ADAPTERS_TOUCH_PREFERENCES.getDescription())
        .isEmpty();
  }

  @Test
  void onlyTheBrowserAdapterUsesTheDesktop() {
    assertThat(violationsOf(ONLY_THE_BROWSER_ADAPTER_USES_THE_DESKTOP))
        .as(ONLY_THE_BROWSER_ADAPTER_USES_THE_DESKTOP.getDescription())
        .isEmpty();
  }

  @Test
  void onlyTheSchedulerAdapterStartsTimers() {
    assertThat(violationsOf(ONLY_THE_SCHEDULER_ADAPTER_STARTS_TIMERS))
        .as(ONLY_THE_SCHEDULER_ADAPTER_STARTS_TIMERS.getDescription())
        .isEmpty();
  }

  @Test
  void onlyTheMainWindowReadsTheSystemClock() {
    assertThat(violationsOf(ONLY_THE_MAIN_WINDOW_READS_THE_SYSTEM_CLOCK))
        .as(ONLY_THE_MAIN_WINDOW_READS_THE_SYSTEM_CLOCK.getDescription())
        .isEmpty();
  }

  @Test
  void dialogsAreNamedAsSuch() {
    assertThat(violationsOf(DIALOGS_ARE_NAMED_AS_SUCH))
        .as(DIALOGS_ARE_NAMED_AS_SUCH.getDescription())
        .isEmpty();
  }

  @Test
  void windowsAreNamedAsSuch() {
    assertThat(violationsOf(WINDOWS_ARE_NAMED_AS_SUCH))
        .as(WINDOWS_ARE_NAMED_AS_SUCH.getDescription())
        .isEmpty();
  }
}
