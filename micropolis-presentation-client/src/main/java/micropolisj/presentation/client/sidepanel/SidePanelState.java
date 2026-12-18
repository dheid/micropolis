package micropolisj.presentation.client.sidepanel;

import java.util.ArrayList;
import java.util.List;

/**
 * Which parts of the side panel are folded away and where the divider below the messages stands,
 * for whatever toolkit draws it. All lengths are in the logical pixels of the interface. Call it on
 * the UI thread only, like the views that listen to it.
 */
public final class SidePanelState {
  /** Room for about five messages, which the evaluation leaves when it unfolds. */
  public static final int MESSAGES_HEIGHT = 120;

  /**
   * Room for the heading, the map around the place and a few lines of text; the notification
   * scrolls if it needs more.
   */
  public static final int NOTIFICATION_HEIGHT = 360;

  /** Room for the heading and a few lines of the evaluation beside a notification. */
  public static final int EVALUATION_ROOM = 80;

  private final List<Runnable> listeners = new ArrayList<>();
  private boolean miniMapFolded;
  private boolean messagesFolded;
  private boolean evaluationFolded;
  private boolean notificationShown;

  /** Where the divider stands, while no notification took the place of the messages. */
  private final DividerPlace divider = new DividerPlace(MESSAGES_HEIGHT);

  /** What the panel draws now. */
  public SidePanelView view() {
    return new SidePanelView(miniMapFolded, messagesFolded, evaluationFolded, notificationShown);
  }

  /** Folds the mini map away, or gives it its place back. */
  public void toggleMiniMap() {
    miniMapFolded = !miniMapFolded;
    notifyListeners();
  }

  /** Folds the messages away, or gives them their place back. */
  public void toggleMessages() {
    messagesFolded = !messagesFolded;
    notifyListeners();
  }

  /** Folds the evaluation away, or gives it its place back. */
  public void toggleEvaluation() {
    evaluationFolded = !evaluationFolded;
    notifyListeners();
  }

  /** Unfolds the evaluation, if it is folded. */
  public void showEvaluation() {
    if (evaluationFolded) {
      toggleEvaluation();
    }
  }

  /**
   * Lets a notification take the place of the messages, and the messages have it back when it
   * closes. Folded messages unfold for every notification, so that none goes unseen.
   */
  public void showNotification(boolean shown) {
    boolean unfolds = shown && messagesFolded;
    if (shown != notificationShown || unfolds) {
      messagesFolded = messagesFolded && !shown;
      notificationShown = shown;
      notifyListeners();
    }
  }

  /**
   * Moves the divider below the messages by {@code delta}, within a panel of {@code available}
   * length; while a notification is shown, the divider stays where the notification put it.
   */
  public void moveDivider(int delta, int available) {
    if (!notificationShown) {
      divider.move(delta, available);
      notifyListeners();
    }
  }

  /** The height of the messages, or of the notification in their place, in {@code available}. */
  public int messagesHeight(int available) {
    if (!notificationShown) {
      return divider.within(available);
    }
    int room = available - EVALUATION_ROOM;
    return Math.max(divider.getPlace(), Math.min(NOTIFICATION_HEIGHT, room));
  }

  /** Has {@code listener} called whenever something changes; returns the undo. */
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
  }

  private void notifyListeners() {
    for (Runnable listener : List.copyOf(listeners)) {
      listener.run();
    }
  }
}
