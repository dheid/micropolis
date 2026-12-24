package micropolisj.presentation.client.audio;

import micropolisj.gameplay.Disaster;

/** Answers whether what a disaster brought still threatens the city. */
@FunctionalInterface
public interface Danger {
  boolean lasts(Disaster disaster);
}
