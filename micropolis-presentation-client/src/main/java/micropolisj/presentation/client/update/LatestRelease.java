package micropolisj.presentation.client.update;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.jspecify.annotations.Nullable;

/** The members of the answer of GitHub that the check reads; absent ones are {@code null}. */
@JsonIgnoreProperties(ignoreUnknown = true)
record LatestRelease(
    @JsonProperty("tag_name") @Nullable String tagName,
    @JsonProperty("html_url") @Nullable String pageAddress,
    boolean draft,
    boolean prerelease) {}
