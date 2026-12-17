package micropolisj.presentation.client.text;

/** The Java runtime and operating system the game runs on. */
public record RuntimeInfo(String javaVersion, String javaVendor, String operatingSystem) {

  public static RuntimeInfo current() {
    return new RuntimeInfo(
        System.getProperty("java.version"),
        System.getProperty("java.vendor"),
        System.getProperty("os.name")
            + " "
            + System.getProperty("os.version")
            + " ("
            + System.getProperty("os.arch")
            + ")");
  }
}
