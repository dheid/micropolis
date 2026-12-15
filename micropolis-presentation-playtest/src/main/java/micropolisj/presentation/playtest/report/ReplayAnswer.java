package micropolisj.presentation.playtest.report;

import java.util.List;

/** The only line of a replay: which game recorded, which replayed, and what it saw again. */
record ReplayAnswer(
    int protocol, SessionRecord recorded, SessionRecord replayed, List<ReplayedFinding> findings) {}
