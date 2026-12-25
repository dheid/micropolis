package micropolisj.presentation.client.score.publishing;

import java.util.Optional;
import micropolisj.presentation.client.score.online.ListedName;
import micropolisj.presentation.client.score.profile.ShownProfile;

/** The profile as it was when the player pressed the button. */
record PressedProfile(ListedName name, Optional<String> country, Optional<String> groupHash)
    implements ShownProfile {}
