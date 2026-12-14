package micropolisj.engine;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.assignableTo;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static micropolisj.testing.GamePackages.FRONT_END;
import static micropolisj.testing.GamePackages.LAUNCHER;
import static micropolisj.testing.GamePackages.PLAYTEST;
import static micropolisj.testing.GamePackages.PRESENTATION_TOOLKITS;
import static micropolisj.testing.GamePackages.SAVE_FORMAT;
import static micropolisj.testing.GamePackages.SIMULATION;
import static micropolisj.testing.GamePackages.SIMULATION_INTERNALS;
import static micropolisj.testing.ProductionClasses.violationsOf;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.lang.ArchRule;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import micropolisj.engine.building.TileBehavior;
import micropolisj.engine.tool.ToolEffect;
import micropolisj.engine.tool.ToolStroke;
import org.junit.jupiter.api.Test;

/**
 * Architecture rules of the simulation, checked in every build: the engine stays headless and
 * independent of any front end, and keeps its save format and tool pattern (AGENTS.md sections 2
 * and 6.1). Determinism has its own rules in {@link DeterminismArchitectureTest}; rules that
 * concern the whole game are in {@code micropolisj.ArchitectureTest} of the front end module, which
 * sees both modules.
 */
class SimulationArchitectureTest {

  /** Methods of the city that only read its state; tools may call them while previewing. */
  private static final Pattern QUERY = Pattern.compile("(get|is|has|test)[A-Z].*");

  /**
   * A simulation that draws, plays sounds or reads input cannot run in headless tests, in the
   * planned simulation runner or behind another front end.
   */
  private static final ArchRule SIMULATION_STAYS_HEADLESS =
      noClasses()
          .that()
          .resideInAnyPackage(SIMULATION, PLAYTEST)
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              Stream.concat(Stream.of(FRONT_END, LAUNCHER), PRESENTATION_TOOLKITS.stream())
                  .toArray(String[]::new))
          .because(
              "the simulation must run without display, sound or input devices and talk to the"
                  + " front end only through listeners");

  /**
   * City files are untrusted input and must be saved atomically, so all disk access stays in the
   * save format package, which validates and writes them, and in the city's load and save methods.
   */
  private static final ArchRule ONLY_LOADING_AND_SAVING_TOUCH_FILES =
      noClasses()
          .that()
          .resideInAPackage(SIMULATION)
          .and()
          .resideOutsideOfPackage(SAVE_FORMAT)
          .and()
          .doNotBelongToAnyOf(Micropolis.class)
          .should()
          .dependOnClassesThat()
          .belongToAnyOf(
              Files.class,
              File.class,
              FileInputStream.class,
              FileOutputStream.class,
              RandomAccessFile.class,
              FileChannel.class)
          .because("loading validates untrusted city files and saving must be atomic");

  /**
   * The save format is a compatibility contract: it describes the state of the city, so that
   * changing a sprite, tool, tile behavior or listener never changes what is written.
   */
  private static final ArchRule SAVE_FORMAT_DEPENDS_ON_STATE_ONLY =
      noClasses()
          .that()
          .resideInAPackage(SAVE_FORMAT)
          .should()
          .dependOnClassesThat(
              assignableTo(Sprite.class)
                  .or(assignableTo(ToolStroke.class))
                  .or(assignableTo(TileBehavior.class))
                  .or(assignableTo(CityListener.class))
                  .or(assignableTo(MapListener.class))
                  .or(assignableTo(EarthquakeListener.class)))
          .because("old saves must always load, whatever the game logic becomes");

  /**
   * A tool only describes its effect; {@link ToolEffect} applies it as a whole after the cost
   * check, so that the preview has no side effects and an unaffordable action is never applied in
   * part.
   */
  private static final ArchRule TOOLS_CHANGE_THE_CITY_ONLY_THROUGH_TOOL_EFFECTS =
      noClasses()
          .that()
          .areAssignableTo(ToolStroke.class)
          .should()
          .callMethodWhere(changesTheCity())
          .because(
              "tools follow the preview/apply pattern (ToolStroke → ToolPreview → ToolEffect)");

  /** Observers towards the front end are interfaces, so that any front end can implement them. */
  private static final ArchRule LISTENERS_ARE_INTERFACES =
      classes()
          .that()
          .resideInAPackage(SIMULATION)
          .and()
          .haveSimpleNameEndingWith("Listener")
          .should()
          .beInterfaces()
          .because("the engine must not prescribe how a front end is built");

  /**
   * A listener that returns something would let the front end steer the simulation and make its
   * result depend on what is shown.
   */
  private static final ArchRule LISTENERS_ONLY_NOTIFY =
      methods()
          .that()
          .areDeclaredInClassesThat()
          .resideInAPackage(SIMULATION)
          .and()
          .areDeclaredInClassesThat()
          .haveSimpleNameEndingWith("Listener")
          .should()
          .haveRawReturnType(void.class)
          .because("the simulation tells the front end what happened and never waits for answers");

  /** Moving objects are easy to find among the many classes of the engine. */
  private static final ArchRule SPRITES_ARE_NAMED_AS_SUCH =
      classes()
          .that()
          .areAssignableTo(Sprite.class)
          .should()
          .haveSimpleNameEndingWith("Sprite")
          .because("trains, planes, monsters and disasters share one recognizable kind of name");

  /**
   * The internal parts of the simulation, sprites, disasters and the evaluation get only the parts
   * of the city they need, never the whole city, which would hide what they depend on.
   */
  private static final ArchRule PARTS_OF_THE_SIMULATION_USE_NARROW_PARTS =
      noClasses()
          .that()
          .resideInAnyPackage(SIMULATION_INTERNALS.toArray(String[]::new))
          .or()
          .resideInAPackage("micropolisj.engine.evaluation..")
          .or()
          .areAssignableTo(Sprite.class)
          .or()
          .belongToAnyOf(Disasters.class)
          .should()
          .dependOnClassesThat()
          .belongToAnyOf(Micropolis.class)
          .because(
              "the whole city as collaborator hides what a part of the simulation needs and couples"
                  + " it to everything");

  private static DescribedPredicate<JavaMethodCall> changesTheCity() {
    return describe(
        "change the city directly",
        call ->
            call.getTargetOwner().isEquivalentTo(Micropolis.class)
                && !QUERY.matcher(call.getName()).matches());
  }

  @Test
  void simulationStaysHeadless() {
    assertThat(violationsOf(SIMULATION_STAYS_HEADLESS))
        .as(SIMULATION_STAYS_HEADLESS.getDescription())
        .isEmpty();
  }

  @Test
  void onlyLoadingAndSavingTouchFiles() {
    assertThat(violationsOf(ONLY_LOADING_AND_SAVING_TOUCH_FILES))
        .as(ONLY_LOADING_AND_SAVING_TOUCH_FILES.getDescription())
        .isEmpty();
  }

  @Test
  void saveFormatDependsOnStateOnly() {
    assertThat(violationsOf(SAVE_FORMAT_DEPENDS_ON_STATE_ONLY))
        .as(SAVE_FORMAT_DEPENDS_ON_STATE_ONLY.getDescription())
        .isEmpty();
  }

  @Test
  void toolsChangeTheCityOnlyThroughToolEffects() {
    assertThat(violationsOf(TOOLS_CHANGE_THE_CITY_ONLY_THROUGH_TOOL_EFFECTS))
        .as(TOOLS_CHANGE_THE_CITY_ONLY_THROUGH_TOOL_EFFECTS.getDescription())
        .isEmpty();
  }

  @Test
  void listenersAreInterfaces() {
    assertThat(violationsOf(LISTENERS_ARE_INTERFACES))
        .as(LISTENERS_ARE_INTERFACES.getDescription())
        .isEmpty();
  }

  @Test
  void listenersOnlyNotify() {
    assertThat(violationsOf(LISTENERS_ONLY_NOTIFY))
        .as(LISTENERS_ONLY_NOTIFY.getDescription())
        .isEmpty();
  }

  @Test
  void spritesAreNamedAsSuch() {
    assertThat(violationsOf(SPRITES_ARE_NAMED_AS_SUCH))
        .as(SPRITES_ARE_NAMED_AS_SUCH.getDescription())
        .isEmpty();
  }

  @Test
  void partsOfTheSimulationUseNarrowParts() {
    assertThat(violationsOf(PARTS_OF_THE_SIMULATION_USE_NARROW_PARTS))
        .as(PARTS_OF_THE_SIMULATION_USE_NARROW_PARTS.getDescription())
        .isEmpty();
  }
}
