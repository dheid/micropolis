package micropolisj.presentation.client.score.profile;

import java.util.Optional;
import micropolisj.presentation.client.score.online.ListedName;

/** What a published run shows of its player, for those who may not change it. */
public interface ShownProfile {

  /** The public name. */
  ListedName name();

  /** The chosen country as its ISO 3166 code. */
  Optional<String> country();

  /** The SHA-256 of the code of the group of friends, if the player is in one. */
  Optional<String> groupHash();
}
