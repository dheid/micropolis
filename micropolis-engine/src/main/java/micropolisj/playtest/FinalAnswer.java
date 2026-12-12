package micropolisj.playtest;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** The last line of a session, for programs such as a CI job. */
record FinalAnswer<S extends Record>(
    int protocol,
    String end,
    int commands,
    int rejected,
    int steps,
    List<Finding> findings,
    @Nullable String report,
    @Nullable S status) {}
