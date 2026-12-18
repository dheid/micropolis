/**
 * Contains the front-end user interface that drives the game.
 *
 * <p>MainWindow and the dialogs only build and connect the parts; decisions live in classes that
 * can be tested without a display, and reach timers, sound and the player through small interfaces.
 * The MicropolisDrawingArea class provides the city renderer, the compose module the mini map.
 */
@NullMarked
package micropolisj.presentation.window;

import org.jspecify.annotations.NullMarked;
