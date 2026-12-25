package micropolisj.presentation.client.score.comparing;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** The groups to choose from, in the order of the options. */
@RequiredArgsConstructor
enum GroupKind {
  EVERYONE("everyone"),
  DESKTOP("desktop"),
  ANDROID("android"),
  COUNTRY("country"),
  FRIENDS("friends");

  /** The name under which it is stored. */
  @Getter(AccessLevel.PACKAGE)
  private final String stored;
}
