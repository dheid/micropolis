package micropolisj.gameplay.power;

/** The coal and the nuclear plants of a city, and the power they supply together. */
public record PlantCount(int coal, int nuclear) {

  /** Tiles that a coal and a nuclear power plant can supply. */
  private static final int COAL_PLANT_CAPACITY = 700;

  private static final int NUCLEAR_PLANT_CAPACITY = 2000;

  /** The number of tiles the plants supply. */
  public int capacity() {
    return coal * COAL_PLANT_CAPACITY + nuclear * NUCLEAR_PLANT_CAPACITY;
  }
}
