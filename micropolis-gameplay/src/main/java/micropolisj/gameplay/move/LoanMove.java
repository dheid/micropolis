package micropolisj.gameplay.move;

/**
 * The loan changed.
 *
 * @param amount what was borrowed, negative for what was repaid
 */
public record LoanMove(int amount) implements PlayerMove {}
