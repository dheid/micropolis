package micropolisj.presentation.playtest.gamescenario;

import com.fasterxml.jackson.annotation.JsonProperty;

/** How the city of a scenario was judged at its deadline. */
public enum Judgement {
  @JsonProperty("won")
  WON,
  @JsonProperty("lost")
  LOST
}
