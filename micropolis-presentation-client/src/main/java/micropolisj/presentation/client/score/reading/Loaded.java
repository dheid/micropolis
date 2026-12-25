package micropolisj.presentation.client.score.reading;

/**
 * A view of a list from what the shelf has.
 *
 * @param view what there is to draw
 * @param due whether the server has to be asked for something of it
 */
record Loaded(BoardView view, boolean due) {}
