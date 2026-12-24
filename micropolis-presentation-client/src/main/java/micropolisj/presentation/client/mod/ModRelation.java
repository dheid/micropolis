package micropolisj.presentation.client.mod;

/**
 * Another mod that a mod needs or cannot run with, and for which versions of it that holds.
 *
 * @param versions a range such as {@code >=1.2 <2}, as the manifest writes it; {@link
 *     ModManifest#ANY_VERSION} if it names none
 */
public record ModRelation(ModId id, String versions) {}
