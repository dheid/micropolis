package micropolisj.presentation.client.score;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * The part of the file that keeps what was published, read by itself and one by one, so that a
 * damaged one costs neither a result nor the key of another publication.
 *
 * @param submissions the publications, missing in a file of an earlier game
 */
record SubmissionDocument(
    @JsonSetter(contentNulls = Nulls.SKIP) @Nullable List<Object> submissions) {}
