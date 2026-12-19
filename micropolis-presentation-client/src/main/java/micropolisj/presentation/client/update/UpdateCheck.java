package micropolisj.presentation.client.update;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.util.Optional;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.build.BuildInfo;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/**
 * Compares the running version with the latest release. The answer of the server is untrusted: it
 * is parsed strictly, drafts and pre-releases are ignored and only a page inside the repository of
 * the game is passed on.
 */
@RequiredArgsConstructor
public final class UpdateCheck {

  private static final Logger LOG = LoggerFactory.getLogger(UpdateCheck.class);
  private static final Pattern RELEASE_PAGE =
      Pattern.compile("https://github\\.com/dheid/micropolis/releases/[A-Za-z0-9._/-]{1,200}");
  private static final JsonMapper JSON = JsonMapper.builder().build();

  private final ReleaseSource source;
  private final String runningVersion;

  /** The check of the running game against GitHub. */
  public static UpdateCheck ofGame() {
    return new UpdateCheck(HttpReleaseSource.ofGame(), BuildInfo.current().version());
  }

  /** Asks the server, which takes a while, so not on the UI thread. */
  public UpdateResult run() {
    Optional<ReleaseVersion> running = ReleaseVersion.parse(runningVersion);
    if (running.isEmpty()) {
      return UpdateResult.failed(UpdateStatus.UNKNOWN_VERSION);
    }
    try {
      return compare(running.get(), JSON.readValue(source.latestRelease(), LatestRelease.class));
    } catch (RateLimitedException e) {
      LOG.warn("The release server refuses more requests", e);
      return UpdateResult.failed(UpdateStatus.RATE_LIMITED);
    } catch (IOException e) {
      LOG.warn("Cannot reach the release server", e);
      return UpdateResult.failed(UpdateStatus.OFFLINE);
    } catch (JacksonException e) {
      LOG.warn("Cannot read the answer of the release server", e);
      return UpdateResult.failed(UpdateStatus.UNREADABLE);
    }
  }

  private static UpdateResult compare(ReleaseVersion running, LatestRelease latest) {
    if (latest.draft() || latest.prerelease()) {
      return UpdateResult.failed(UpdateStatus.UP_TO_DATE);
    }
    String tag = latest.tagName();
    String page = latest.pageAddress();
    Optional<ReleaseVersion> newest = tag == null ? Optional.empty() : ReleaseVersion.parse(tag);
    if (newest.isEmpty() || !isReleasePage(page)) {
      return UpdateResult.failed(UpdateStatus.UNREADABLE);
    }
    if (newest.get().compareTo(running) <= 0) {
      return UpdateResult.failed(UpdateStatus.UP_TO_DATE);
    }
    return new UpdateResult(
        UpdateStatus.NEWER, checkNotNull(tag).replaceFirst("^[vV]", ""), checkNotNull(page));
  }

  /** Only addresses below the releases of this repository, without ways out of it. */
  private static boolean isReleasePage(@Nullable String address) {
    return address != null && RELEASE_PAGE.matcher(address).matches() && !address.contains("..");
  }
}
