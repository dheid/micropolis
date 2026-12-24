package micropolisj.presentation.client.audio;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * What the player and the played city say about the sounds, asked anew for each sound, so that a
 * change takes effect at once.
 *
 * @param enabled whether the city makes sounds at all
 * @param toolSoundsEnabled whether the names of the tools are spoken
 * @param volume how loud the sounds are, as the player set it
 * @param set the sound set of the mode of the played city
 */
public record SoundChoices(
    BooleanSupplier enabled,
    BooleanSupplier toolSoundsEnabled,
    IntSupplier volume,
    Supplier<SoundSet> set) {}
