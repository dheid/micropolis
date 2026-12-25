package micropolisj.presentation.client.score.accepting;

import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.gameplay.generation.TerrainShares;
import micropolisj.gameplay.replay.RunFoundings;
import micropolisj.gameplay.run.RunStart;
import micropolisj.presentation.client.newcity.CityNames;
import micropolisj.presentation.client.newcity.NewMap;
import micropolisj.presentation.client.score.ChallengeTarget;
import micropolisj.presentation.client.score.challenge.ChallengeCode;

/** Founds the cities of challenges. */
@RequiredArgsConstructor
final class ChallengeCities {
  private final Supplier<City> cities;

  /** Plays the city under its generated name. */
  private final BiConsumer<City, String> onPlay;

  /** The ids of the runs. */
  private final LongSupplier ids;

  /** Takes up the target of each run that begins. */
  private final Consumer<ChallengeTarget> onBegin;

  /** Founds a city on the map of the code, which playing the returned map plays. */
  NewMap map(ChallengeCode code) {
    City city = cities.get();
    RunFoundings.generateMap(city, code.seed());
    return new NewMap(
        city.getMapSource(), TerrainShares.ofTiles(city.getCityMap()), asked -> play(city, code));
  }

  private void play(City city, ChallengeCode code) {
    long id = ids.getAsLong();
    RunFoundings.choose(city, code.mode(), code.level());
    RunFoundings.begin(city, RunStart.CHALLENGE, code.seed(), id);
    // the target is kept before the city is played, so that whoever follows the city finds it
    onBegin.accept(new ChallengeTarget(id, code.category(), code.target(), /* told= */ false));
    onPlay.accept(city, CityNames.forMap(city.getCityMap(), Locale.getDefault()));
  }
}
