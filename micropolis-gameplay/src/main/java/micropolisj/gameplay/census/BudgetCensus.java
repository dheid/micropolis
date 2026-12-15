package micropolisj.gameplay.census;

/** The numbers the budget is based on, kept while the next map scan counts again. */
public record BudgetCensus(
    int totalPop, int roadTotal, int railTotal, int fireStationCount, int policeCount) {}
