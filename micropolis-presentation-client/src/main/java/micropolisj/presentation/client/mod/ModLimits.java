package micropolisj.presentation.client.mod;

/** What a mod may hold at most, checked before a file is read ({@code docs/MODS.md}). */
final class ModLimits {

  private static final long MEBIBYTE = 1024L * 1024;

  static final long MAX_MOD_BYTES = 500 * MEBIBYTE;

  /** For each JSON and Lua file, the manifest included. */
  static final int MAX_TEXT_FILE_BYTES = (int) MEBIBYTE;

  /** Files and folders, ignored files too, so that a folder with other things is not searched. */
  static final int MAX_FILES = 5_000;

  /** Characters of a name, a version, a license and the like. */
  static final int MAX_LINE_LENGTH = 100;

  static final int MAX_DESCRIPTION_LENGTH = 2_000;

  /** Authors, dependencies and the like. */
  static final int MAX_LIST_ENTRIES = 100;

  private ModLimits() {}

  /** The size as players know it, such as {@code 500 MiB}. */
  static String inMebibytes(long bytes) {
    return bytes / MEBIBYTE + " MiB";
  }
}
