package micropolisj.playtest;

import org.jspecify.annotations.Nullable;

/**
 * One line of the output: the result of a command or, as RFC 9457 names it, the problem that kept
 * it from being carried out. Absent members are left out.
 */
record Response(
    @Nullable Integer protocol,
    @Nullable Record result,
    @Nullable Problem error,
    @Nullable Integer skipped) {}
