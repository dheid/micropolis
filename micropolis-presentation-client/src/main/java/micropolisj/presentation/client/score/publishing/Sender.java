package micropolisj.presentation.client.score.publishing;

import micropolisj.presentation.client.score.online.Platform;
import micropolisj.presentation.client.score.profile.ShownProfile;

/**
 * Who publishes.
 *
 * @param profile the public name and country of the player
 * @param gameVersion the version of this game
 * @param platform what it runs on
 */
public record Sender(ShownProfile profile, String gameVersion, Platform platform) {

  /** This sender with the profile as it is now, which later changes leave alone. */
  Sender asPressed() {
    return new Sender(
        new PressedProfile(profile.name(), profile.country(), profile.groupHash()),
        gameVersion,
        platform);
  }
}
