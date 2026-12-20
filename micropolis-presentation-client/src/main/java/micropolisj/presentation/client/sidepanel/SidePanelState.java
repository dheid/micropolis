package micropolisj.presentation.client.sidepanel;

import java.util.ArrayList;
import java.util.List;

/**
 * Which parts of the side panel are folded away and whether a notification takes the place of the
 * messages, for whatever toolkit draws it. All lengths are in the logical pixels of the interface.
 * Call it on the UI thread only, like the views that listen to it.
 */
public final class SidePanelState {
  /**
   * Room for the heading, the map around the place and a few lines of text; the notification
   * scrolls if it needs more.
   */
  public static final int NOTIFICATION_HEIGHT = 360;

  private final List<Runnable> listeners = new ArrayList<>();
  private boolean miniMapFolded;
  private boolean messagesFolded;
  private boolean evaluationFolded;
  private boolean chronicleFolded;
  private boolean notificationShown;
  private int evaluationCalls;

  /** What the panel draws now. */
  public SidePanelView view() {
    return new SidePanelView(
        miniMapFolded,
        messagesFolded,
        evaluationFolded,
        chronicleFolded,
        notificationShown,
        evaluationCalls);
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

  /** Folds the chronicle away, or gives it its place back. */
  public void toggleChronicle() {
    chronicleFolded = !chronicleFolded;
    notifyListeners();
  }

  /** Unfolds the evaluation, if it is folded, and has the views point at it. */
  public void showEvaluation() {
    evaluationFolded = false;
    evaluationCalls++;
    notifyListeners();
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
