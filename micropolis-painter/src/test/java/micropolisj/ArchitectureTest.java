package micropolisj;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.GeneralCodingRules.ACCESS_STANDARD_STREAMS;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static micropolisj.testing.GamePackages.CLIENT;
import static micropolisj.testing.GamePackages.FRONT_END;
import static micropolisj.testing.GamePackages.LAUNCHER;
import static micropolisj.testing.GamePackages.PAINTER;
import static micropolisj.testing.GamePackages.PLAYTEST;
import static micropolisj.testing.GamePackages.SIMULATION;
import static micropolisj.testing.GamePackages.TOP_LEVEL_SLICES;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.lang.ArchRule;
import java.beans.XMLDecoder;
import java.beans.XMLEncoder;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.junit.jupiter.api.Test;

/**
 * Architecture rules of the whole game, checked in every build. They live in the painter module,
 * because only there all modules are on the class path. Rules for the inside of the simulation are
 * in {@code micropolisj.engine.SimulationArchitectureTest}, rules for the inside of the front end
 * in {@code micropolisj.gui.FrontEndArchitectureTest}, rules for the inside of the playtest in
 * {@code micropolisj.playtest.PlaytestArchitectureTest}.
 */
class ArchitectureTest {

  private static final String LAUNCHER_LAYER = "Launcher";
  private static final String FRONT_END_LAYER = "Front end";
  private static final String CLIENT_LAYER = "Client";
  private static final String SIMULATION_LAYER = "Simulation";
  private static final String PLAYTEST_LAYER = "Playtest";
  private static final String PAINTER_LAYER = "Painter";

  /**
   * Dependencies point from the launcher to the front end to the simulation, never back, so that
   * the simulation can be tested headless and driven by another front end or a simulation runner.
   */
  private static final ArchRule LAYERS_DEPEND_DOWNWARDS_ONLY =
      layeredArchitecture()
          .consideringOnlyDependenciesInLayers()
          .layer(LAUNCHER_LAYER)
          .definedBy(LAUNCHER)
          .layer(FRONT_END_LAYER)
          .definedBy(FRONT_END)
          .layer(CLIENT_LAYER)
          .definedBy(CLIENT)
          .layer(SIMULATION_LAYER)
          .definedBy(SIMULATION)
          .layer(PLAYTEST_LAYER)
          .definedBy(PLAYTEST)
          .layer(PAINTER_LAYER)
          .definedBy(PAINTER)
          .whereLayer(PAINTER_LAYER)
          .mayNotBeAccessedByAnyLayer()
          .whereLayer(PLAYTEST_LAYER)
          .mayOnlyBeAccessedByLayers(PAINTER_LAYER)
          .whereLayer(LAUNCHER_LAYER)
          .mayNotBeAccessedByAnyLayer()
          .whereLayer(FRONT_END_LAYER)
          .mayOnlyBeAccessedByLayers(LAUNCHER_LAYER, PAINTER_LAYER)
          .whereLayer(CLIENT_LAYER)
          .mayOnlyBeAccessedByLayers(LAUNCHER_LAYER, FRONT_END_LAYER, PAINTER_LAYER)
          .whereLayer(SIMULATION_LAYER)
          .mayOnlyBeAccessedByLayers(
              LAUNCHER_LAYER, CLIENT_LAYER, FRONT_END_LAYER, PLAYTEST_LAYER, PAINTER_LAYER)
          .because("the simulation knows nothing about how it is shown");

  /** Cycles between packages would tie them together, so that none could be split off again. */
  private static final ArchRule TOP_LEVEL_PACKAGES_ARE_FREE_OF_CYCLES =
      slices()
          .matching(TOP_LEVEL_SLICES)
          .should()
          .beFreeOfCycles()
          .because("each package must remain replaceable and testable on its own");

  /**
   * Mutable static state survives a new city, leaks between tests and hides dependencies; constants
   * stay allowed. Compiler-generated fields are left out, because they are not ours.
   */
  private static final ArchRule STATIC_FIELDS_ARE_CONSTANTS =
      fields()
          .that()
          .areStatic()
          .and()
          .doNotHaveModifier(JavaModifier.SYNTHETIC)
          .should()
          .beFinal()
          .because(
              "state belongs to the city or the window that owns it and is passed in through"
                  + " constructors");

  /**
   * The game logs through System.Logger; standard streams get lost in a desktop game. Only the
   * entry point of the playtest session talks through them, because they are its interface.
   */
  private static final ArchRule NO_STANDARD_STREAMS =
      noClasses()
          .that()
          .doNotHaveFullyQualifiedName("micropolisj.playtest.Playtest")
          .should(ACCESS_STANDARD_STREAMS)
          .because("output on standard streams gets lost in a desktop game");

  /** One logging API keeps log configuration and output in one place. */
  private static final ArchRule NO_JAVA_UTIL_LOGGING =
      noClasses()
          .should()
          .dependOnClassesThat()
          .resideInAPackage("java.util.logging..")
          .because("the game logs through System.Logger");

  /** Stack traces belong into the log or the error dialog, never onto the console. */
  private static final ArchRule NO_STACK_TRACES_ON_THE_CONSOLE =
      noClasses()
          .should()
          .callMethodWhere(printsAStackTraceToTheConsole())
          .because("errors are logged with System.Logger or shown to the player");

  /**
   * City files come from other players and are untrusted; deserializing objects, running scripts or
   * loading classes by name would let a file execute code.
   */
  private static final ArchRule GAME_DATA_IS_NEVER_EXECUTED =
      noClasses()
          .should()
          .dependOnClassesThat()
          .belongToAnyOf(
              ObjectInputStream.class, ObjectOutputStream.class, XMLDecoder.class, XMLEncoder.class)
          .orShould()
          .dependOnClassesThat()
          .resideInAPackage("javax.script..")
          .orShould()
          .callMethodWhere(loadsAClassByName())
          .because("game data is read by our own validating parsers only");

  /** Exceptions are recognizable by name, so that error handling reads as such. */
  private static final ArchRule EXCEPTIONS_ARE_NAMED_AS_SUCH =
      classes()
          .that()
          .areAssignableTo(Exception.class)
          .should()
          .haveSimpleNameEndingWith("Exception")
          .because("a name that ends in Exception tells at once what a type is for");

  /** Any exception type, because calls name the type of the exception they are made on. */
  private static DescribedPredicate<JavaMethodCall> printsAStackTraceToTheConsole() {
    return describe(
        "print a stack trace to the console",
        call ->
            "printStackTrace".equals(call.getName())
                && call.getTarget().getRawParameterTypes().isEmpty()
                && call.getTargetOwner().isAssignableTo(Throwable.class));
  }

  private static DescribedPredicate<JavaMethodCall> loadsAClassByName() {
    return describe(
        "load a class by name",
        call ->
            call.getTargetOwner().isEquivalentTo(Class.class) && "forName".equals(call.getName()));
  }

  @Test
  void layersDependDownwardsOnly() {
    assertThat(violationsOf(LAYERS_DEPEND_DOWNWARDS_ONLY))
        .as(LAYERS_DEPEND_DOWNWARDS_ONLY.getDescription())
        .isEmpty();
  }

  @Test
  void topLevelPackagesAreFreeOfCycles() {
    assertThat(violationsOf(TOP_LEVEL_PACKAGES_ARE_FREE_OF_CYCLES))
        .as(TOP_LEVEL_PACKAGES_ARE_FREE_OF_CYCLES.getDescription())
        .isEmpty();
  }

  @Test
  void staticFieldsAreConstants() {
    assertThat(violationsOf(STATIC_FIELDS_ARE_CONSTANTS))
        .as(STATIC_FIELDS_ARE_CONSTANTS.getDescription())
        .isEmpty();
  }

  @Test
  void noClassWritesToStandardStreams() {
    assertThat(violationsOf(NO_STANDARD_STREAMS))
        .as(NO_STANDARD_STREAMS.getDescription())
        .isEmpty();
  }

  @Test
  void noClassUsesJavaUtilLogging() {
    assertThat(violationsOf(NO_JAVA_UTIL_LOGGING))
        .as(NO_JAVA_UTIL_LOGGING.getDescription())
        .isEmpty();
  }

  @Test
  void noClassPrintsStackTracesToTheConsole() {
    assertThat(violationsOf(NO_STACK_TRACES_ON_THE_CONSOLE))
        .as(NO_STACK_TRACES_ON_THE_CONSOLE.getDescription())
        .isEmpty();
  }

  @Test
  void gameDataIsNeverExecuted() {
    assertThat(violationsOf(GAME_DATA_IS_NEVER_EXECUTED))
        .as(GAME_DATA_IS_NEVER_EXECUTED.getDescription())
        .isEmpty();
  }

  @Test
  void exceptionsAreNamedAsSuch() {
    assertThat(violationsOf(EXCEPTIONS_ARE_NAMED_AS_SUCH))
        .as(EXCEPTIONS_ARE_NAMED_AS_SUCH.getDescription())
        .isEmpty();
  }
}
