package micropolisj.testing;

import java.util.List;

/**
 * The packages of the game as ArchUnit package patterns, kept in one place so that the architecture
 * rules follow when a package is renamed or added.
 *
 * <p>{@code ..} at the end matches the package and all its subpackages; a pattern without it
 * matches exactly one package.
 */
@SuppressWarnings("PMD.DataClass") // constants shared by the architecture tests
public final class GamePackages {

  /** Everything of the game; parent of all other packages. */
  public static final String GAME = "micropolisj";

  /** The entry point that wires front end and simulation; the package itself only. */
  public static final String LAUNCHER = "micropolisj";

  /** The simulation: city state, rules, tools, sprites, loading and saving. */
  public static final String SIMULATION = "micropolisj.engine..";

  /** The front end: windows, rendering, sound output, input handling and settings. */
  public static final String FRONT_END = "micropolisj.gui..";

  /** One slice per top-level package of the game, for the cycle check. */
  public static final String TOP_LEVEL_SLICES = "micropolisj.(*)..";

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

  private GamePackages() {}
}
