package micropolisj.presentation.window;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.assignableTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.equivalentTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static micropolisj.testing.GamePackages.CLIENT;
import static micropolisj.testing.GamePackages.FOUNDATION;
import static micropolisj.testing.GamePackages.FRONT_END;
import static micropolisj.testing.GamePackages.LAUNCHER;
import static micropolisj.testing.GamePackages.SIMULATION;
import static micropolisj.testing.GamePackages.SUBSYSTEMS;
import static micropolisj.testing.GamePackages.WINDOW;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.lang.ArchRule;
import java.awt.Desktop;
import java.awt.FileDialog;
import java.time.InstantSource;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Architecture rules of the front end, checked in every build. The environment (prompts, sound,
 * preferences, desktop, clock) is reached only through small adapters behind interfaces, so that
 * all other front end logic runs in headless tests with fakes (AGENTS.md section 5.4a). To add an
 * adapter, name it in the matching rule. The rules of the module and its layers are in the same
 * class, because each test JVM that checks a rule reads all classes of the game for it, which takes
 * several seconds of CPU time.
 */
class FrontEndArchitectureTest {

  private static final String SUBSYSTEMS_LAYER = "Subsystems";
  private static final String WINDOW_LAYER = "Window";

  /** The Compose front end, which the window module hosts on the class path (#806). */
  private static final String COMPOSE = "micropolisj.presentation.compose..";

  /** Methods of java.time and System that read the clock of the computer. */
  private static final Set<String> SYSTEM_CLOCK_METHODS =
      Set.of("now", "system", "systemUTC", "systemDefaultZone", "currentTimeMillis", "nanoTime");

  /**
   * The file dialogs of the system need a display; the player chooses files through {@code
   * UserPrompts}, whose adapter asks the composables of the Compose module.
   */
  private static final ArchRule ONLY_PROMPT_ADAPTERS_OPEN_DIALOG_BOXES =
      onlyAdaptersUse("file dialogs", assignableTo(FileDialog.class));

  /**
   * Tests run without a sound card; logic plays through {@code SoundOutput} and {@code
   * MusicOutput}.
   */
  private static final ArchRule ONLY_THE_SOUND_ADAPTER_PLAYS_SOUND =
      onlyAdaptersUse(
          "the sound system",
          resideInAPackage("javax.sound.."),
          "micropolisj.subsystem.audio.sample.WaveEffect",
          "micropolisj.subsystem.audio.JavaSoundMusicDevice",
          "micropolisj.subsystem.audio.SourceDataMusicLine");

  /** Tests must not change the settings of the player; logic uses {@code PreferenceStore}. */
  private static final ArchRule ONLY_THE_PREFERENCE_ADAPTERS_TOUCH_PREFERENCES =
      onlyAdaptersUse(
          "the preferences of the system",
          resideInAPackage("java.util.prefs.."),
          "micropolisj.presentation.window.JavaPreferenceStore",
          "micropolisj.Micropolis");

  /**
   * Tests must not open a browser or depend on the session of the machine; logic opens links
   * through {@code Browser} and gets the session and the screen as calls of {@code ScreenPresence}.
   */
  private static final ArchRule ONLY_THE_DESKTOP_ADAPTERS_USE_THE_DESKTOP =
      onlyAdaptersUse(
          "the desktop",
          equivalentTo(Desktop.class),
          "micropolisj.subsystem.platform.DesktopBrowser",
          "micropolisj.subsystem.platform.ScreenPresence");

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

  /**
   * The APIs a class of the window module is bound to; Android has none of them. The classes that
   * wire the Compose application are platform code too.
   */
  private static final List<String> PLATFORM_APIS =
      List.of(
          "java.awt..",
          "javax.sound..",
          "javax.imageio..",
          "javax.accessibility..",
          "java.util.prefs..",
          COMPOSE);

  /**
   * Toolkit-free logic belongs in the client, so that an Android front end can use it instead of
   * rewriting it. The subsystems are not covered, because their toolkit-free helpers serve their
   * own platform services. Synthetic classes, such as the switch tables of the compiler, belong to
   * the class that declares them.
   */
  private static final ArchRule WINDOW_MODULE_HOLDS_ONLY_PLATFORM_CODE =
      classes()
          .that()
          .resideInAPackage(WINDOW)
          .and()
          .doNotHaveSimpleName("package-info")
          .and()
          .doNotHaveSimpleName("module-info")
          .and()
          .doNotHaveModifier(JavaModifier.SYNTHETIC)
          .should(new PlatformDependency(PLATFORM_APIS, List.of(WINDOW)))
          .because(
              "toolkit-free front-end logic belongs in the client, which every front end shares");

  /**
   * The layers of the front end (docs/ARCHITECTURE.md): the window uses the subsystems, never the
   * other way round. Both live in the window module, so only this rule keeps the order; it also
   * fails on a class of the front end that is in none of the layers. The launcher, the client, the
   * Compose front end and the simulation lie outside the layers.
   */
  private static final ArchRule FRONT_END_IS_LAYERED =
      layeredArchitecture()
          .consideringOnlyDependenciesInLayers()
          .ensureAllClassesAreContainedInArchitectureIgnoring(
              LAUNCHER, CLIENT, COMPOSE, SIMULATION, FOUNDATION)
          .layer(SUBSYSTEMS_LAYER)
          .definedBy(SUBSYSTEMS)
          .layer(WINDOW_LAYER)
          .definedBy(WINDOW)
          .whereLayer(WINDOW_LAYER)
          .mayNotBeAccessedByAnyLayer()
          .whereLayer(SUBSYSTEMS_LAYER)
          .mayOnlyBeAccessedByLayers(WINDOW_LAYER)
          .because("platform services and sound must serve the window without knowing it");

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
  void windowModuleHoldsOnlyPlatformCode() {
    assertThat(violationsOf(WINDOW_MODULE_HOLDS_ONLY_PLATFORM_CODE))
        .as(WINDOW_MODULE_HOLDS_ONLY_PLATFORM_CODE.getDescription())
        .isEmpty();
  }

  @Test
  void frontEndIsLayered() {
    assertThat(violationsOf(FRONT_END_IS_LAYERED))
        .as(FRONT_END_IS_LAYERED.getDescription())
        .isEmpty();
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
  void onlyTheDesktopAdaptersUseTheDesktop() {
    assertThat(violationsOf(ONLY_THE_DESKTOP_ADAPTERS_USE_THE_DESKTOP))
        .as(ONLY_THE_DESKTOP_ADAPTERS_USE_THE_DESKTOP.getDescription())
        .isEmpty();
  }

  @Test
  void onlyTheMainWindowReadsTheSystemClock() {
    assertThat(violationsOf(ONLY_THE_MAIN_WINDOW_READS_THE_SYSTEM_CLOCK))
        .as(ONLY_THE_MAIN_WINDOW_READS_THE_SYSTEM_CLOCK.getDescription())
        .isEmpty();
  }
}
