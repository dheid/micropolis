package micropolisj.presentation.client.ambience;

import java.util.Set;
import java.util.random.RandomGenerator;

/** A single sound that comes from any of the tiles it belongs to, at its times of the day. */
record SingleRule(SingleSound sound, Set<TileGroup> groups, HeardAt times) {
  void offerTo(AmbienceMix mix, AmbienceMoment moment, RandomGenerator random) {
    if (times.includes(moment) && moment.survey().share(groups) > 0) {
      mix.single(sound, () -> moment.survey().anyPlace(moment.map().tiles(), groups, random));
    }
  }
}
