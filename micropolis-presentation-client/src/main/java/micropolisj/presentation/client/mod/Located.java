package micropolisj.presentation.client.mod;

import tools.jackson.databind.annotation.JsonDeserialize;

/** A value of a JSON file with the line where it starts, so that a later check can name it. */
@JsonDeserialize(using = LocatedDeserializer.class)
record Located<T>(T value, int line) {}
