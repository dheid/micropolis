package micropolisj.presentation.client.score.reading;

/** Where the files of the lists come from. */
@FunctionalInterface
interface ListSource {

  /** The largest file that is read. */
  int MAX_BYTES = 256 * 1024;

  /**
   * Asks for a file; blocks until the answer is there.
   *
   * @param path the path of the file below the folder of the lists
   */
  ListAnswer fetch(String path);
}
