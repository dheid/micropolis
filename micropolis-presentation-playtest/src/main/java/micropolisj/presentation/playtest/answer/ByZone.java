package micropolisj.presentation.playtest.answer;

/** A number for each kind of zone; a negative demand means there are too many. */
record ByZone(int residential, int commercial, int industrial) {}
