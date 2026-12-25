package micropolisj.presentation.client.score.comparing;

import java.util.Optional;

/**
 * Everything the dialog of the group shows.
 *
 * @param code the code of the group of the player, empty while they are in none
 * @param problem why the last text was not taken as a code
 * @param leaving whether the game asks if the player wants to leave the group
 */
public record GroupView(Optional<String> code, Optional<String> problem, boolean leaving) {}
