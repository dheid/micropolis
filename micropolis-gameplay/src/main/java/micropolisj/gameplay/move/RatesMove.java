package micropolisj.gameplay.move;

/**
 * The budget changed; these are all rates after the change.
 *
 * @param taxRate the tax rate in percent
 * @param road the wanted funding of roads and rails, 1 is full
 * @param police the wanted funding of the police stations, 1 is full
 * @param fire the wanted funding of the fire stations, 1 is full
 */
public record RatesMove(int taxRate, double road, double police, double fire)
    implements PlayerMove {}
