package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.api.Test;

class PopulationDropTest {

  private final ShrinkingCity city = new ShrinkingCity();

  @Test
  void admitsADropWithoutAKnownCause() {
    city.populate(100, 10);
    city.advise(4);
    city.populate(40, 10);
    city.advise(8);

    assertThat(city.getMessages()).containsExactly(MicropolisMessage.POPULATION_DROP);
  }

  @Test
  void saysNothingOfASmallDrop() {
    city.populate(100, 10);
    city.advise(4);
    city.populate(95, 10);
    city.advise(8);

    assertThat(city.getMessages()).isEmpty();
  }

  @Test
  void saysNothingOfASmallTownLosingItsPeople() {
    city.populate(20, 0);
    city.advise(4);
    city.populate(5, 0);
    city.advise(8);

    assertThat(city.getMessages()).isEmpty();
  }

  @Test
  void saysNothingWhenThePopulationGrows() {
    city.populate(40, 10);
    city.advise(4);
    city.populate(100, 10);
    city.advise(8);

    assertThat(city.getMessages()).isEmpty();
  }

  @Test
  void saysItOnlyOnceWhileThePopulationKeepsFalling() {
    city.populate(100, 10);
    city.advise(4);
    city.populate(60, 10);
    city.advise(8);
    city.populate(30, 10);
    city.advise(12);

    assertThat(city.getMessages()).containsExactly(MicropolisMessage.POPULATION_DROP);
  }

  @Test
  void saysItAgainAfterAYear() {
    city.populate(100, 10);
    city.advise(4);
    city.populate(60, 10);
    city.advise(8);
    city.populate(30, 10);
    city.advise(72);

    assertThat(city.getMessages())
        .containsExactly(MicropolisMessage.POPULATION_DROP, MicropolisMessage.POPULATION_DROP);
  }
}
