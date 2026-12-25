package micropolisj.presentation.client.score.comparing;

import java.time.Clock;
import java.util.Optional;
import java.util.function.Supplier;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.reading.ListReader;
import micropolisj.presentation.client.setting.PreferenceStore;

/**
 * What the view of the online lists is made of.
 *
 * @param reader reads the lists
 * @param setting whether the player allows it
 * @param preferences keeps the choices of the view
 * @param profileCountry the country of the player, if they chose one; it is only read
 * @param scores the local list, empty while it is being read
 * @param clock tells what day it is, in the time zone of the player
 */
public record OnlineSources(
    ListReader reader,
    OnlineSetting setting,
    PreferenceStore preferences,
    Supplier<Optional<String>> profileCountry,
    Supplier<Optional<LocalScores>> scores,
    Clock clock) {}
