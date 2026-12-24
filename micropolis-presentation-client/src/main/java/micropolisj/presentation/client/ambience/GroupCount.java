package micropolisj.presentation.client.ambience;

import lombok.Getter;

/** How much of the view a group of tiles takes, each tile counted with its weight. */
final class GroupCount {
  @Getter private float weight;

  void reset() {
    weight = 0;
  }

  void add(float tileWeight) {
    weight += tileWeight;
  }
}
