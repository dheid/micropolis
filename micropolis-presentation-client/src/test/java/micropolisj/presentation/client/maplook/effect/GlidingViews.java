package micropolisj.presentation.client.maplook.effect;

import micropolisj.presentation.client.map.MapView;

/** A view of 120 by 100 tiles of 16 pixels, shown in 400 by 320 pixels at the tile 10, 10. */
final class GlidingViews {
  /** The pixel whose tile must stay put while zooming; it lies a quarter into its tile. */
  static final int POINTER = 100;

  private GlidingViews() {}

  static MapView view() {
    MapView view = new MapView(120, 100, 16);
    view.resize(400, 320);
    view.scrollTo(160, 160);
    return view;
  }

  static ViewGlider gliding(MapView view) {
    ViewGlider glider = new ViewGlider(view);
    glider.setGliding(true);
    return glider;
  }
}
