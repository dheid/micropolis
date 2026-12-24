package micropolisj.presentation.client.ambience;

/** The times of the day at which a single sound is heard. */
enum HeardAt {
  DAY,
  NIGHT,
  ANY_TIME;

  boolean includes(AmbienceMoment moment) {
    return switch (this) {
      case DAY -> !moment.dark();
      case NIGHT -> moment.dark();
      case ANY_TIME -> true;
    };
  }
}
