package micropolisj.presentation.client.forecast;

import micropolisj.presentation.client.query.ZoneQueryBoard;

/**
 * The cards of the query and of the forecast would cover each other, so that opening one closes the
 * other.
 */
public final class OneCard {
  private OneCard() {}

  public static void between(PreviewMode previews, ZoneQueryBoard queries) {
    previews.subscribe(() -> {
      if (!(previews.getState() instanceof NoPreview)) {
        queries.dismiss();
      }
    });
    queries.subscribe(() -> {
      if (queries.answer().isPresent()) {
        previews.dismiss();
      }
    });
  }
}
