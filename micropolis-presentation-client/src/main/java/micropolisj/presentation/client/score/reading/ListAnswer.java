package micropolisj.presentation.client.score.reading;

import com.google.common.io.ByteSource;
import org.jspecify.annotations.Nullable;

/**
 * What asking for a file of the lists gave: the file, the reason why it could not be read, or
 * neither of them if the server has no such file.
 */
record ListAnswer(@Nullable ByteSource file, @Nullable ListProblem problem) {

  static ListAnswer found(byte[] file) {
    return new ListAnswer(ByteSource.wrap(file.clone()), /* problem= */ null);
  }

  static ListAnswer missing() {
    return new ListAnswer(/* file= */ null, /* problem= */ null);
  }

  static ListAnswer failed(ListProblem problem) {
    return new ListAnswer(/* file= */ null, problem);
  }

  boolean isMissing() {
    return file == null && problem == null;
  }
}
