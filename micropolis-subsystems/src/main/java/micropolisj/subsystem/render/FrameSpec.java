package micropolisj.subsystem.render;

/** One image layer of a tile and its position within the source image. */
record FrameSpec(SourceImage image, int offsetX, int offsetY) {

  /** Reads an image name with an optional offset, written as {@code name@x,y}. */
  static FrameSpec parse(String layer) {
    String[] parts = layer.split("@", 2);
    SourceImage image = SourceImage.load(parts[0]);
    String[] offsets = layer.indexOf('@') < 0 ? new String[0] : parts[parts.length - 1].split(",");
    int offsetX = offsets.length > 0 ? Integer.parseInt(offsets[0]) : 0;
    int offsetY = offsets.length > 1 ? Integer.parseInt(offsets[1]) : 0;
    return new FrameSpec(image, offsetX, offsetY);
  }
}
