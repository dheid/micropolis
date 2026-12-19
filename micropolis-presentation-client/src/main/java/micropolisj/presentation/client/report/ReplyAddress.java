package micropolisj.presentation.client.report;

import java.util.regex.Pattern;

/** The e-mail address the player may leave for questions. */
public final class ReplyAddress {

  // what the report server takes too; names with other letters are rare and would be refused there
  private static final Pattern ADDRESS =
      Pattern.compile("[\\w%+'-]+(?:\\.[\\w%+'-]+)*@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)+");

  private ReplyAddress() {}

  /** Whether the text is an address or empty, because the player need not leave one. */
  public static boolean isAcceptable(String address) {
    return address.isBlank() || ADDRESS.matcher(address.strip()).matches();
  }
}
