package micropolisj.presentation.client.score.comparing;

import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;

/** The group chosen above the list, which is kept. */
@RequiredArgsConstructor
final class ChosenGroup {

  private static final String KEY = "score.list_group";

  private final OnlineSources sources;

  /** The groups to choose from; the list of friends is one only for a member of a group. */
  List<GroupKind> offered() {
    boolean member = sources.profile().group().isPresent();
    return Arrays.stream(GroupKind.values())
        .filter(group -> group != GroupKind.FRIENDS || member)
        .toList();
  }

  GroupKind get() {
    String stored = sources.preferences().get(KEY, "");
    return offered().stream()
        .filter(group -> group.getStored().equals(stored))
        .findFirst()
        .orElse(GroupKind.EVERYONE);
  }

  /** Chooses an option of those offered; whether that changed anything. */
  boolean choose(int option) {
    GroupKind next = offered().get(option);
    if (next == get()) {
      return false;
    }
    sources.preferences().store(KEY, next.getStored());
    return true;
  }

  /** Chooses everybody for good if the list of a group that the player left was chosen. */
  void dropLeftGroup() {
    if (sources.profile().group().isEmpty()
        && GroupKind.FRIENDS.getStored().equals(sources.preferences().get(KEY, ""))) {
      sources.preferences().store(KEY, GroupKind.EVERYONE.getStored());
    }
  }
}
