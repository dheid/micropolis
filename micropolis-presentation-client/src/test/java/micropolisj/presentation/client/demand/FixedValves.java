package micropolisj.presentation.client.demand;

import micropolisj.gameplay.DemandView;

/** Valves of a fixed demand, without a city. */
record FixedValves(int res, int com, int ind) implements DemandView {
  @Override
  public int getResValve() {
    return res;
  }

  @Override
  public int getComValve() {
    return com;
  }

  @Override
  public int getIndValve() {
    return ind;
  }

  @Override
  public boolean isResCap() {
    return false;
  }

  @Override
  public boolean isComCap() {
    return false;
  }

  @Override
  public boolean isIndCap() {
    return false;
  }

  @Override
  public int getTotalPopulation() {
    return 0;
  }
}
