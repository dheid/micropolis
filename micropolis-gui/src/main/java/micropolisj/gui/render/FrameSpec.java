package micropolisj.gui.render;

/** One image layer of a tile and its position within the source image. */
record FrameSpec(SourceImage image, int offsetX, int offsetY) {}
