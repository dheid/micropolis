package micropolisj.gameplay.census;

/** What moved a demand valve in one update: the ratio of its market and the bonus of the taxes. */
record ValvePush(double ratio, int taxBonus) {}
