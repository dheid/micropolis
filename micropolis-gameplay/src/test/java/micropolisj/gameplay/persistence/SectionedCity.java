package micropolisj.gameplay.persistence;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import micropolisj.gameplay.statistics.History;

/** Bytes of city files with and without the sections after the classic layout. */
final class SectionedCity {
  static final int WIDTH = 120;
  static final int HEIGHT = 100;

  /** The length of a city in the classic layout, without the sections that follow it. */
  static final int CLASSIC_LENGTH = 27_120;

  /** The length of a mode section: the code of the mode and the bits of the rules. */
  private static final int CLASSIC_MODE_LENGTH = Integer.BYTES + Long.BYTES;

  private SectionedCity() {}

  /** The bytes of {@link ExampleCity} as the game saves it. */
  static byte[] savedBytes() {
    return CityFile.toBytes(
        ExampleCity.VALUES, new History(), new char[HEIGHT][WIDTH], (x, y) -> false);
  }

  /**
   * The saved bytes without the sections, as the classic editions and older releases write them.
   */
  static byte[] classicBytes() {
    return Arrays.copyOf(savedBytes(), CLASSIC_LENGTH);
  }

  /** The classic layout, the signature, a version and the given sections. */
  static byte[] sectioned(int version, byte[] sections) throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    DataOutputStream out = new DataOutputStream(bytes);
    out.write(classicBytes());
    out.write("SECTIONS".getBytes(StandardCharsets.US_ASCII));
    out.writeShort(version);
    out.write(sections);
    return bytes.toByteArray();
  }

  /** A budget section that claims the given length and holds the given values. */
  static byte[] budgetSection(int length, int... values) throws IOException {
    ByteArrayOutputStream content = new ByteArrayOutputStream();
    DataOutputStream out = new DataOutputStream(content);
    for (int value : values) {
      out.writeInt(value);
    }
    return section("BDGT", length, content.toByteArray());
  }

  /** The mode section of a classic city: the classic code and no rules. */
  static byte[] classicModeSection() throws IOException {
    return section("MODE", CLASSIC_MODE_LENGTH, new byte[CLASSIC_MODE_LENGTH]);
  }

  /** A city whose only section is a chronicle with the given content. */
  static byte[] chronicled(byte[] content) throws IOException {
    return sectioned(1, section("CHRN", content.length, content));
  }

  /** A section with a tag, the length it claims and its content. */
  static byte[] section(String tag, int length, byte[] content) throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    DataOutputStream out = new DataOutputStream(bytes);
    out.write(tag.getBytes(StandardCharsets.US_ASCII));
    out.writeInt(length);
    out.write(content);
    return bytes.toByteArray();
  }
}
