package micropolisj.presentation.client.sidepanel;

/**
 * What a side panel draws of its {@link SidePanelState}: which parts are folded away and whether a
 * notification takes the place of the messages. {@code evaluationCalls} counts the calls for the
 * evaluation, so that a view can point at it each time, even when it is open already.
 */
public record SidePanelView(
    boolean miniMapFolded,
    boolean messagesFolded,
    boolean evaluationFolded,
    boolean chronicleFolded,
    boolean notificationShown,
    int evaluationCalls) {}
