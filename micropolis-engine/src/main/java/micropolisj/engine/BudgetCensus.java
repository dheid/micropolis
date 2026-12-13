package micropolisj.engine;

/** The numbers the budget is based on, kept while the next map scan counts again. */
record BudgetCensus(
    int totalPop, int roadTotal, int railTotal, int fireStationCount, int policeCount) {}
