/**
 * What the buildings of the modern mode do in a step: one behavior per building, built on the base
 * of the classic buildings. A behavior only runs for a building that stands, whether or not the
 * rule that offers its tool is still on.
 *
 * <p>Internal to the simulation: {@code module-info.java} does not export this package, and the
 * architecture tests keep other modules out of it.
 */
@NullMarked
package micropolisj.gameplay.modernbuilding;

import org.jspecify.annotations.NullMarked;
