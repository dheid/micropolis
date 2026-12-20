package micropolisj.presentation.client.history;

import static com.google.common.base.Preconditions.checkArgument;

import com.google.common.collect.ImmutableList;
import java.util.List;

/**
 * One history of the city. Branches share the moments of their common past, so keeping several
 * costs little memory.
 *
 * @param number counts the branches of a city from 0, so that the player can tell them apart
 * @param moments the oldest first
 */
public record Branch(int number, List<Moment> moments) {

  public Branch {
    moments = List.copyOf(moments);
  }

  Branch with(Moment moment) {
    return new Branch(number, ImmutableList.<Moment>builder().addAll(moments).add(moment).build());
  }

  /** The branch up to and including the moment, which it must hold. */
  List<Moment> until(Moment moment) {
    int place = moments.indexOf(moment);
    checkArgument(place >= 0, "branch %s does not hold the moment", number);
    return moments.subList(0, place + 1);
  }

  /** The branch without its oldest moment of the kind if it holds more than {@code limit}. */
  Branch limited(MomentKind kind, int limit) {
    if (moments.stream().filter(moment -> moment.kind() == kind).count() <= limit) {
      return this;
    }
    Moment oldest =
        moments.stream().filter(moment -> moment.kind() == kind).findFirst().orElseThrow();
    int place = moments.indexOf(oldest);
    return new Branch(
        number,
        ImmutableList.<Moment>builder()
            .addAll(moments.subList(0, place))
            .addAll(moments.subList(place + 1, moments.size()))
            .build());
  }
}
