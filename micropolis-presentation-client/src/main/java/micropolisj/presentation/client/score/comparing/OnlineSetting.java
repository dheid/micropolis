package micropolisj.presentation.client.score.comparing;

/** Whether the player allows the game to load the online lists. */
public interface OnlineSetting {

  /** Asked from any thread. */
  boolean isOn();

  /** The player pressed the button that allows it. */
  void switchOn();
}
