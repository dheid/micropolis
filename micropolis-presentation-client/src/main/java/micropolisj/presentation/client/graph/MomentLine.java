package micropolisj.presentation.client.graph;

import micropolisj.presentation.client.chronicle.ChronicleLine;

/**
 * A moment as the list below a graph reads it.
 *
 * @param sort what it is
 * @param line its date and text
 */
public record MomentLine(MomentSort sort, ChronicleLine line) {}
