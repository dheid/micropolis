package micropolisj.presentation.client.score.profile;

import java.util.Optional;

/** The group of friends of the player, and the country that the lists start with. */
public interface GroupMembership {

  /** The code of the group of friends, if the player is in one. */
  Optional<GroupCode> group();

  /** How server and lists know that group. */
  Optional<String> groupHash();

  /** The chosen country as its ISO 3166 code. */
  Optional<String> country();

  /** Keeps the code; the player is in one group at a time. */
  void joinGroup(GroupCode code);

  /** Forgets the code; what was published stays in the list of the group. */
  void leaveGroup();
}
