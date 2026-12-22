package micropolisj.gameplay.view;

import micropolisj.gameplay.CensusView;

/** The numbers the last scans counted: those of the map scan and of the power scan. */
public interface ScanNumbers extends CensusView {

  /** How much of the capacity of the power plants is in use. */
  PowerSupply getPowerSupply();
}
