package micropolisj.gameplay.persistence;

/**
 * A cell whose tile number the classic layout of a city file cannot hold.
 *
 * @param index the place of the cell in the order of the map data, {@code x * height + y}
 * @param number the tile number of the cell
 */
record ExtendedTile(int index, int number) {}
