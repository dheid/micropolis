package micropolisj.presentation.client.audio;

import micropolisj.foundation.audio.SoundFamily;

/** A sound by the name that its files have in every sound set, and its family. */
record NamedSound(String name, SoundFamily family) {}
