package micropolisj.presentation.client.score.comparing;

/** A player who joined a group and looks at its list. */
final class InGroup {

  static final String CODE = "0123-4567-89AB-CDEF-P";

  static final String FOLDER = "group-54e398fe435d9332e8dda50c4afbc349";

  static final String EVERYONE = "everyone";

  private static final int FRIENDS = 4;

  static OnlineModel looking(Comparing player, String typed) {
    OnlineModel model = player.shown();
    model.getGroup().join(typed);
    model.choose(OnlineFilter.GROUP, FRIENDS);
    return model;
  }

  static OnlineChoice groups(OnlineModel model) {
    return model.view().choices().stream()
        .filter(choice -> choice.filter() == OnlineFilter.GROUP)
        .findFirst()
        .orElseThrow();
  }

  private InGroup() {}
}
