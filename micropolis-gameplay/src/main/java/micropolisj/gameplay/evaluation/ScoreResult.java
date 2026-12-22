package micropolisj.gameplay.evaluation;

/** The score of a city and the shortcoming that cost it the most points. */
record ScoreResult(double score, ScoreLoss greatestLoss) {}
