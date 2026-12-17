package micropolisj.subsystem.render;

import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class SourceImage {
  @Getter private final Image image;

  /** The graphic of this name among the resources. */
  static SourceImage load(String fileName) {
    URL png = SourceImage.class.getResource("/game-images/tiles/" + fileName + ".png");
    return new SourceImage(new ImageIcon(png).getImage());
  }
}
