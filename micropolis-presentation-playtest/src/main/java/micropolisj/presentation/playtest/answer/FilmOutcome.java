package micropolisj.presentation.playtest.answer;

/** Where the film was written and how long it is; {@code steps} are the simulation steps filmed. */
public record FilmOutcome(String file, int frames, double seconds, int steps) {}
