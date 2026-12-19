package micropolisj.presentation.client.update;

/**
 * The result of a check.
 *
 * @param version the number of the newer release without a leading v, empty unless {@link
 *     UpdateStatus#NEWER}
 * @param address the release page, always inside the repository of the game, empty unless {@link
 *     UpdateStatus#NEWER}
 */
public record UpdateResult(UpdateStatus status, String version, String address) {

  /** A result that carries no release. */
  public static UpdateResult failed(UpdateStatus status) {
    return new UpdateResult(status, "", "");
  }
}
