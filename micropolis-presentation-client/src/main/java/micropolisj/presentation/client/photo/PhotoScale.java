package micropolisj.presentation.client.photo;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** How many times the classic tile size a tile of the picture has. */
@RequiredArgsConstructor
public enum PhotoScale {
  ONE(1),
  TWO(2),
  FOUR(4);

  @Getter private final int factor;
}
