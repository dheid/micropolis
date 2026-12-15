// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.window.secret;

import java.text.MessageFormat;
import java.util.Set;
import java.util.function.Consumer;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.text.GuiStrings;

/** The secrets the player has found so far, kept with the settings. */
@RequiredArgsConstructor
public final class Secrets {
  private final UserSettings settings;
  private final Consumer<String> announce;

  /** Reports to these secrets what the player stumbles over. */
  @Getter private final SecretFinder finder = new SecretFinder(this::found);

  /** Keeps a secret and announces it, unless it was found before. */
  public void found(Secret secret) {
    if (settings.rememberSecret(secret.name())) {
      announce.accept(MessageFormat.format(text("secret.announcement"), describe(secret)));
    }
  }

  public boolean isAnyFound() {
    return !settings.getFoundSecrets().isEmpty();
  }

  /** The found secrets and how many are still hidden. */
  public String list() {
    Set<String> found = settings.getFoundSecrets();
    StringBuilder list = new StringBuilder(160);
    int hidden = 0;
    for (Secret secret : Secret.values()) {
      if (found.contains(secret.name())) {
        list.append(describe(secret)).append('\n');
      } else {
        hidden++;
      }
    }
    return list.append('\n')
        .append(MessageFormat.format(text("secrets.remaining"), hidden))
        .toString();
  }

  private static String describe(Secret secret) {
    return text("secret." + secret.name());
  }

  private static String text(String key) {
    return GuiStrings.STRINGS.getString(key);
  }
}
