package micropolisj.presentation.client.score.reading;

import java.util.Optional;
import java.util.function.Function;
import micropolisj.presentation.client.score.online.ListContent;

/**
 * A file of a list and how it is read.
 *
 * @param path the path below the folder of the lists
 * @param reader reads the file, empty for one that does not count
 */
record ListFile<T extends ListContent>(String path, Function<byte[], Optional<T>> reader) {}
