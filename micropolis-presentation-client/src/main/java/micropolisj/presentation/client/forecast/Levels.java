package micropolisj.presentation.client.forecast;

/** The averages of an area of one city, or how much those of two cities differ. */
record Levels(int landValue, int crime, int pollution) {

  Levels minus(Levels other) {
    return new Levels(
        landValue - other.landValue, crime - other.crime, pollution - other.pollution);
  }
}
