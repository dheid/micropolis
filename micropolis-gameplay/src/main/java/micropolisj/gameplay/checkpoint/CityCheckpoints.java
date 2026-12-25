package micropolisj.gameplay.checkpoint;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkState;

import java.util.List;
import java.util.Random;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.CityStorage;
import micropolisj.gameplay.economy.CityLoan;
import micropolisj.gameplay.evaluation.CityEval;
import micropolisj.gameplay.persistence.CityRecord;
import micropolisj.gameplay.sprite.SpriteStates;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import micropolisj.gameplay.statistics.Chronicle;
import micropolisj.gameplay.statistics.ChronicleContent;

/**
 * Takes checkpoints of a city and brings it back to them. A generator does not tell where it is in
 * its sequence, so taking a checkpoint draws a new seed and lets the city continue from it. Both
 * the city and a restored copy therefore need a {@link Random}.
 */
public final class CityCheckpoints {

  private final CityParts parts;
  private final CityStorage storage;
  private final List<Checkpointed> states;

  public CityCheckpoints(CityParts parts, CityEval evaluation, CityStorage storage) {
    this.parts = parts;
    this.storage = storage;
    DemandState demand = new DemandState(parts.getDemand());
    states =
        List.of(
            parts.getClock(),
            new MapState(parts.getMap()),
            new CensusState(parts.getCensus()),
            demand,
            parts.getAdvisor(),
            parts.getFinances().getBudget(),
            new HistoryState(parts.getHistory()),
            parts.getPowerGrid(),
            parts.getScans(),
            state ->
                parts.getDisasters().setFloodCnt(state.sync(parts.getDisasters().getFloodCnt())),
            evaluation,
            new SpriteStates(parts),
            state -> {
              CityLoan loan = parts.getFinances().getLoan();
              state.since(StateLayout.LOAN, loan, loan::clear);
            },
            state ->
                state.since(
                    StateLayout.TRIP_CENSUS,
                    parts.getCensus().getTrips(),
                    parts.getCensus().getTrips()::clear),
            state -> {
              WorkingCounterState working = new WorkingCounterState(parts.getCensus());
              state.since(StateLayout.WORKING_COUNTERS, working, working::clear);
            },
            state ->
                state.since(
                    StateLayout.CITY_CENTER,
                    parts.getScans().getCenters().getTrust(),
                    parts.getScans().getCenters().getTrust()::forget),
            state -> {
              CoastalSeaportState coastal = new CoastalSeaportState(parts.getCensus());
              state.since(StateLayout.COASTAL_SEAPORTS, coastal, coastal::assumeAllCoastal);
            },
            state -> parts.getPowerGrid().syncSupply(state),
            demand::syncBrakes,
            state -> {
              Chronicle chronicle = parts.getHistory().getChronicle();
              state.since(StateLayout.TAX_RATE, chronicle, chronicle::forgetTaxRate);
            },
            state ->
                state.since(
                    StateLayout.DISASTER_RESPITE,
                    parts.getDisasters().getRespite(),
                    parts.getDisasters().getRespite()::forget),
            state ->
                state.since(
                    StateLayout.ZONE_POWER_COUNTS,
                    parts.getPowerGrid().getLossNotice(),
                    parts.getPowerGrid().getLossNotice()::forget),
            state -> {
              WindPlantState wind = new WindPlantState(parts.getCensus());
              state.since(StateLayout.WIND_PLANTS, wind, wind::forget);
            },
            state -> {
              SolarPlantState solar = new SolarPlantState(parts.getCensus());
              state.since(StateLayout.SOLAR_PLANTS, solar, solar::forget);
            },
            state -> {
              MuseumState museums = new MuseumState(parts.getCensus());
              state.since(StateLayout.MUSEUMS, museums, museums::forget);
            },
            state -> {
              TrainStationState stations = new TrainStationState(parts.getCensus());
              state.since(StateLayout.TRAIN_STATIONS, stations, stations::forget);
            },
            state -> {
              CultureBuildingState culture = new CultureBuildingState(parts.getCensus());
              state.since(StateLayout.CULTURE_BUILDINGS, culture, culture::forget);
            },
            state -> {
              CityHallState halls = new CityHallState(parts.getCensus());
              state.since(StateLayout.CITY_HALLS, halls, halls::forget);
            },
            state ->
                state.since(
                    StateLayout.GOALS,
                    parts.getSettings().getGoals(),
                    parts.getSettings().getGoals()::clear));
  }

  /** The city as it is now. From now on its chance follows the seed of the checkpoint. */
  public CityCheckpoint capture() {
    Random random = seedableRandom();
    long seed = random.nextLong();
    random.setSeed(seed);
    return checkpoint(seed);
  }

  /**
   * The city as it is now for a copy that is only looked at, such as a forecast: the chance of this
   * city is left alone, so that looking changes nothing. The copy therefore does not live through
   * what this city will, and the same city in the same week gives the same checkpoint.
   */
  public CityCheckpoint captureForCopy() {
    return checkpoint(parts.getClock().getCityTime());
  }

  private CityCheckpoint checkpoint(long seed) {
    StateCursor cursor = StateCursor.writing();
    states.forEach(state -> state.sync(cursor));
    return new CityCheckpoint(seed, storage.capture(), StateLayout.CURRENT, cursor.written());
  }

  /**
   * Replaces the city with the one of the checkpoint and tells the listeners. A run notes that the
   * city went back and keeps its aids.
   */
  public void restore(CityCheckpoint checkpoint) {
    CityRecord values = checkpoint.values();
    // the header belongs to the file the city was loaded from, not to a moment
    storage.restore(values.withFileHeader(parts.getSettings().getFileHeader()));
    StateCursor cursor = StateCursor.reading(checkpoint.state(), checkpoint.layout());
    states.forEach(state -> state.sync(cursor));
    checkArgument(cursor.isAtEnd(), "the checkpoint holds more than the city");
    seedableRandom().setSeed(checkpoint.randomSeed());
    parts.getRun().wentBack(values.run(), parts.getClock().getLastCollectedWeek());

    parts.getMapEvents().wholeMapChanged();
    parts.getMapEvents().overlaysChanged();
    parts.getCityEvents().demandChanged();
    parts.getCityEvents().fundsChanged();
    parts.getCityEvents().evaluationChanged();
    // last, because the listeners of those events add to the chronicle
    ChronicleContent chronicle = values.chronicle();
    parts
        .getHistory()
        .getChronicle()
        .restore(chronicle != null ? chronicle : ChronicleContent.EMPTY);
  }

  private Random seedableRandom() {
    checkState(parts.getRandom() instanceof Random, "a checkpoint needs a java.util.Random");
    return (Random) parts.getRandom();
  }
}
