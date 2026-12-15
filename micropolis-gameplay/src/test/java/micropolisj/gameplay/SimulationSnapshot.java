package micropolisj.gameplay;

/** Compact fingerprint of the observable city state. */
record SimulationSnapshot(
    int cityTime, int totalPop, int resPop, int comPop, int indPop, int funds, int mapHash) {}
