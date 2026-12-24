package micropolisj.testing;

import java.util.List;
import java.util.stream.Stream;

/**
 * The packages of the game as ArchUnit package patterns, kept in one place so that the architecture
 * rules follow when a package is renamed or added.
 *
 * <p>{@code ..} at the end matches the package and all its subpackages; a pattern without it
 * matches exactly one package.
 */
@SuppressWarnings("PMD.DataClass") // constants shared by the architecture tests
public final class GamePackages {

  private static final String MODERN_BUILDINGS = "micropolisj.gameplay.modernbuilding..";

  /** Everything of the game; parent of all other packages. */
  public static final String GAME = "micropolisj";

  /** The entry point that wires front end and simulation; the package itself only. */
  public static final String LAUNCHER = "micropolisj";

  /**
   * Tile data, geometry and the read and event contracts that the simulation, the subsystems of the
   * front end and the presentation share ({@code micropolis-foundation}); it knows none of them.
   */
  public static final String FOUNDATION = "micropolisj.foundation..";

  /** The simulation: city state, rules, tools, sprites, loading and saving. */
  public static final String SIMULATION = "micropolisj.gameplay..";

  /**
   * The services the window builds on: platform services and sound output, in the window module
   * {@code micropolis-presentation-window}. They know no window.
   */
  public static final String SUBSYSTEMS = "micropolisj.subsystem..";

  /**
   * Everything that shows the city or takes commands for it: the client, the front ends and the
   * painter; only the launcher lies outside its package.
   */
  public static final String PRESENTATION = "micropolisj.presentation..";

  /**
   * The main window with the controllers next to it and the secrets it finds ({@code
   * micropolis-presentation-window}): they wire the composables and subsystems, and nothing below
   * uses them.
   */
  public static final String WINDOW = "micropolisj.presentation.window..";

  /**
   * The desktop front end around the composables: the window, input handling and settings, and the
   * subsystems below them that offer platform services and play sounds.
   */
  public static final List<String> FRONT_END = List.of(SUBSYSTEMS, WINDOW);

  public static final String CLIENT = "micropolisj.presentation.client..";

  /** Everything that reads, checks and applies mods, which are untrusted input. */
  public static final String MODS = "micropolisj.presentation.client.mod..";

  /** The headless playtest session: a second front end that reads commands as text. */
  public static final String PLAYTEST = "micropolisj.presentation.playtest..";

  /** The Compose module, a part of the presentation without Swing. */
  public static final String COMPOSE = "micropolisj.presentation.compose..";

  /** Draws the pictures of the playtest with the front end; the only one that knows both. */
  public static final String PAINTER = "micropolisj.presentation.painter..";

  /** Loading and saving city files: the save format, its validation and atomic writing. */
  public static final String SAVE_FORMAT = "micropolisj.gameplay.persistence..";

  /** One slice per subpackage of the simulation; the city itself in the parent is in none. */
  public static final String SIMULATION_SLICES = "micropolisj.gameplay.(*)..";

  /** One slice per subpackage of the playtest; the session in the parent is in none. */
  public static final String PLAYTEST_SLICES = "micropolisj.presentation.playtest.(*)..";

  /** One slice per subsystem of the front end. */
  public static final String SUBSYSTEM_SLICES = "micropolisj.subsystem.(*)..";

  public static final String CLIENT_SLICES = "micropolisj.presentation.client.(*)..";

  /**
   * What a city is made of and remembers on top of its map in the foundation: money, statistics,
   * messages, settings, the scenario it plays, its goals, its run and its save file. These packages
   * describe the city without running it.
   */
  public static final List<String> CITY_MODEL =
      List.of(
          "micropolisj.gameplay.economy..",
          "micropolisj.gameplay.statistics..",
          "micropolisj.gameplay.event..",
          "micropolisj.gameplay.setting..",
          "micropolisj.gameplay.scenario..",
          "micropolisj.gameplay.goal..",
          "micropolisj.gameplay.run..",
          "micropolisj.gameplay.state..",
          SAVE_FORMAT);

  /**
   * What the rules of the simulation measure and move: census and demand, overlays, route search,
   * sprites and the read-only views of a running city. They read the city model and know no rule.
   */
  public static final List<String> SIMULATION_SERVICES =
      List.of(
          "micropolisj.gameplay.census..",
          "micropolisj.gameplay.overlay..",
          "micropolisj.gameplay.power..",
          "micropolisj.gameplay.route..",
          "micropolisj.gameplay.sprite..",
          "micropolisj.gameplay.view..");

  /**
   * The rules that change the city: tile behaviors, disasters, tools, the evaluation and the map
   * generator. They build on the services and the city model; nothing below uses them.
   */
  public static final List<String> SIMULATION_RULES =
      List.of(
          "micropolisj.gameplay.building..",
          "micropolisj.gameplay.disaster..",
          "micropolisj.gameplay.tool..",
          "micropolisj.gameplay.evaluation..",
          "micropolisj.gameplay.generation..",
          MODERN_BUILDINGS);

  /**
   * The parts of the simulation that only the simulation itself uses: tile behaviors, overlays,
   * route search, sprites, census and demand, and disasters. {@code module-info.java} does not
   * export them.
   */
  public static final List<String> SIMULATION_INTERNALS =
      List.of(
          "micropolisj.gameplay.building..",
          "micropolisj.gameplay.census..",
          "micropolisj.gameplay.disaster..",
          MODERN_BUILDINGS,
          "micropolisj.gameplay.overlay..",
          "micropolisj.gameplay.power..",
          "micropolisj.gameplay.route..",
          "micropolisj.gameplay.sprite..");

  /**
   * The city and what acts on it: the city in the parent package with its internal parts, tools,
   * evaluation and the map generator. They call the city and the city calls them.
   */
  public static final List<String> GAMEPLAY =
      List.of(
          "micropolisj.gameplay",
          "micropolisj.gameplay.building..",
          "micropolisj.gameplay.census..",
          "micropolisj.gameplay.disaster..",
          MODERN_BUILDINGS,
          "micropolisj.gameplay.overlay..",
          "micropolisj.gameplay.route..",
          "micropolisj.gameplay.sprite..",
          "micropolisj.gameplay.tool..",
          "micropolisj.gameplay.evaluation..",
          "micropolisj.gameplay.generation..",
          MODERN_BUILDINGS);

  /**
   * Toolkits for windows, graphics, input and sound, the ones in use and the common ones for Java
   * games, so that none of them slips into the simulation.
   */
  public static final List<String> PRESENTATION_TOOLKITS =
      List.of(
          "java.awt..",
          "javax.swing..",
          "javax.sound..",
          "javax.imageio..",
          "javax.accessibility..",
          "java.applet..",
          "javafx..",
          "org.lwjgl..",
          "com.badlogic.gdx..",
          "com.jme3..",
          "org.eclipse.swt..");

  /**
   * What the simulation, the client and the playtest must not use: the Swing front end with its
   * launcher and every presentation toolkit.
   */
  public static final List<String> FRONT_END_LAUNCHER_AND_TOOLKITS =
      Stream.of(FRONT_END, List.of(LAUNCHER), PRESENTATION_TOOLKITS).flatMap(List::stream).toList();

  private GamePackages() {}
}
