package micropolisj.presentation.client.map;

import java.util.function.Consumer;
import micropolisj.presentation.client.pie.PieMenu;

/**
 * What the input on the large map is handed to: the mouse, the wheel and the keyboard cursor, and
 * what happens when the map gets the focus. {@code guard} runs every reaction, so that a failure is
 * reported instead of lost.
 */
public record MapInput(
    MapPointer pointer,
    MapWheel wheel,
    MapCursor cursor,
    PieMenu pie,
    Runnable focused,
    Consumer<Runnable> guard) {}
