package micropolisj.presentation.client.audio;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

/** What the crowd does, each with the name that the files of its two sizes start with. */
@RequiredArgsConstructor
@Accessors(fluent = true)
enum CrowdVoice {
  CHEER("crowd-cheer"),
  GRUMBLE("crowd-grumble"),
  BOO("crowd-boo");

  @Getter private final String file;
}
