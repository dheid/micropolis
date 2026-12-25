package micropolisj.presentation.client.score.publishing;

import java.security.PublicKey;
import java.util.Collection;
import micropolisj.presentation.client.score.online.ListSignature;
import micropolisj.presentation.client.score.online.RunStatus;
import micropolisj.presentation.client.score.online.StatusState;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.json.JsonMapper;

/** The signed file that says what became of a run. */
final class SignedStatus {

  private static final JsonMapper JSON =
      JsonMapper.builder().enable(EnumFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL).build();

  private SignedStatus() {}

  /** What the file says, {@link CheckState#UNKNOWN} for anything that no key of the game signed. */
  static RunCheck read(byte[] file, String path, Collection<PublicKey> keys) {
    return ListSignature.open(file, path, keys)
        .map(SignedStatus::parse)
        .orElse(new RunCheck(CheckState.UNKNOWN, null));
  }

  private static RunCheck parse(String content) {
    try {
      RunStatus status = JSON.readValue(content, RunStatus.class);
      if (status.state() == null) {
        return new RunCheck(CheckState.UNKNOWN, null);
      }
      return status.state() == StatusState.LISTED
          ? new RunCheck(CheckState.LISTED, null)
          : new RunCheck(CheckState.REFUSED, status.reason());
    } catch (JacksonException e) {
      return new RunCheck(CheckState.UNKNOWN, null);
    }
  }
}
