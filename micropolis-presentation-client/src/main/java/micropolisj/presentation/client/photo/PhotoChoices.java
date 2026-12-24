package micropolisj.presentation.client.photo;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * What the player chose for the picture: the part of the map, the scale, the chalk and the caption.
 */
@RequiredArgsConstructor
public final class PhotoChoices {
  private final Runnable changed;
  @Getter private PhotoRegion region = PhotoRegion.VIEW;
  @Getter private PhotoScale scale = PhotoScale.ONE;
  @Getter private boolean withChalk;
  @Getter private boolean withCaption;

  public void chooseRegion(PhotoRegion chosen) {
    region = chosen;
    changed.run();
  }

  public void chooseScale(PhotoScale chosen) {
    scale = chosen;
    changed.run();
  }

  public void includeCaption(boolean included) {
    withCaption = included;
    changed.run();
  }

  public void includeChalk(boolean included) {
    withChalk = included;
    changed.run();
  }

  /** The picture that the choices describe, of what {@code source} shows. */
  public PhotoFrame frameOf(PhotoSource source) {
    PhotoArea area = region == PhotoRegion.WHOLE_MAP ? source.wholeMap() : source.visibleTiles();
    return new PhotoFrame(area, scale, withChalk);
  }
}
