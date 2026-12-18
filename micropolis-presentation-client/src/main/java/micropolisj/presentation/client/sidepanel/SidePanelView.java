package micropolisj.presentation.client.sidepanel;

/**
 * What a side panel draws of its {@link SidePanelState}: which parts are folded away and whether a
 * notification takes the place of the messages.
 */
public record SidePanelView(
    boolean miniMapFolded,
    boolean messagesFolded,
    boolean evaluationFolded,
    boolean notificationShown) {}
