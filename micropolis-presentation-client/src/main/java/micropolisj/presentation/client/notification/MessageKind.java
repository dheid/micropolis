package micropolisj.presentation.client.notification;

/** The sort of a line of the message log, which a front end marks in a color of its own. */
public enum MessageKind {
  /** Advice of the city's people: what the city needs. */
  ADVICE,
  /** Something went wrong in the city: a warning. */
  ALERT,
  /** A disaster or an accident. */
  DISASTER,
  /** Something to celebrate. */
  MILESTONE
}
