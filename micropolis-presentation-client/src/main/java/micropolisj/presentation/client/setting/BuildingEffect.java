package micropolisj.presentation.client.setting;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** The effects that show what a building of the modern mode does. */
@Getter
@RequiredArgsConstructor
public enum BuildingEffect implements EffectSwitch {
  /** The blades of the wind power plants turn (#1231). */
  TURNING_ROTORS("turning_rotors", GpuUse.REQUIRED, /* animates= */ true),
  /** A glint of the sun runs over the panels of the solar power plants (#1232). */
  PANEL_GLINTS("panel_glints", GpuUse.REQUIRED, /* animates= */ true);

  private final String key;
  private final GpuUse gpuUse;
  private final boolean animates;
}
