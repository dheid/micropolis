package micropolisj.gui.render;

import java.awt.Image;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class SourceImage {
  @Getter private final Image image;
}
