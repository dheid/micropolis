package micropolisj.presentation.client.maplook.light;

/**
 * The light of one moment: the tint of the phase {@code from}, mixed with the one of {@code to},
 * {@code toPermille} of it. In the middle of a phase both are that phase and the mix is 0.
 */
public record LightMix(DayPhase from, DayPhase to, int toPermille) {}
