package micropolisj.foundation.audio;

import java.net.URL;

/** A sound that is due: the file to play and how important it is. */
public record SoundCue(URL file, SoundFamily family) {}
