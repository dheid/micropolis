package micropolisj.presentation.client.score.comparing;

import java.time.Clock;
import java.util.Optional;
import java.util.function.Supplier;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.profile.GroupCode;
import micropolisj.presentation.client.score.profile.GroupMembership;
import micropolisj.presentation.client.score.reading.ListReader;
import micropolisj.presentation.client.setting.PreferenceStore;

/**
 * What the view of the online lists is made of.
 *
 * @param reader reads the lists
 * @param setting whether the player allows it
 * @param preferences keeps the choices of the view
 * @param profile the country of the player, which is only read, and their group of friends
 * @param scores the local list, empty while it is being read
 * @param clock tells what day it is, in the time zone of the player
 * @param newCodes makes the code of a new group
 */
public record OnlineSources(
    ListReader reader,
    OnlineSetting setting,
    PreferenceStore preferences,
    GroupMembership profile,
    Supplier<Optional<LocalScores>> scores,
    Clock clock,
    Supplier<GroupCode> newCodes) {}
