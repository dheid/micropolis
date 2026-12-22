package micropolisj.presentation.client.status;

import micropolisj.presentation.client.setting.MapLight;

/** What the switch for the light of the map shows: the chosen light, and whether it can change. */
record LightSwitch(MapLight light, boolean changeable) {}
