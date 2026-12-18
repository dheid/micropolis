package micropolisj.presentation.client.demand;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** The kinds of zones the gauge has a bar for, with the left edge of the bar on the picture. */
@RequiredArgsConstructor
public enum DemandZone {
  RESIDENTIAL(8),
  COMMERCIAL(17),
  INDUSTRIAL(26);

  @Getter(AccessLevel.PACKAGE)
  private final int left;
}
