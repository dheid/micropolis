package micropolisj.presentation.client.sidepanel;

import java.util.ArrayList;
import java.util.List;

/**
 * Which parts of the side panel are folded away, for whatever toolkit draws it. All lengths are in
 * the logical pixels of the interface. Call it on the UI thread only, like the views that listen to
 * it.
 */
public final class SidePanelState {
  private final List<Runnable> listeners = new ArrayList<>();
  private boolean miniMapFolded;
  private boolean messagesFolded;
  private boolean evaluationFolded;
  private boolean goalsFolded;
  private boolean chronicleFolded;
  private int evaluationCalls;
  private int miniMapCalls;

  /** What the panel draws now. */
  public SidePanelView view() {
    return new SidePanelView(
        miniMapFolded,
        messagesFolded,
        evaluationFolded,
        goalsFolded,
        chronicleFolded,
        evaluationCalls,
        miniMapCalls);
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

  /** Folds the goals away, or gives them their place back. */
  public void toggleGoals() {
    goalsFolded = !goalsFolded;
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

  /** Unfolds the small map, if it is folded, and has the views point at it. */
  public void showMiniMap() {
    miniMapFolded = false;
    miniMapCalls++;
    notifyListeners();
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
