package micropolisj.presentation.client.menu;

import micropolisj.presentation.client.history.TimeTravelRestore;
import micropolisj.presentation.client.persistence.AutosaveRestore;

/** The ways back to an earlier state of the city: an autosave and the timeline of the city. */
public record Restores(AutosaveRestore autosaves, TimeTravelRestore timeTravel) {}
