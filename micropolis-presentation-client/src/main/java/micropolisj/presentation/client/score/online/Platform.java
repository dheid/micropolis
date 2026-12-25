package micropolisj.presentation.client.score.online;

import com.fasterxml.jackson.annotation.JsonProperty;

/** What a run was played on. */
public enum Platform {
  @JsonProperty("desktop")
  DESKTOP,
  @JsonProperty("android")
  ANDROID
}
