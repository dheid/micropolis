package micropolisj.presentation.playtest.answer;

import micropolisj.gameplay.view.DemandBrake;

/** What holds the demand for each kind of zone back. */
public record BrakesByZone(
    DemandBrake residential, DemandBrake commercial, DemandBrake industrial) {}
