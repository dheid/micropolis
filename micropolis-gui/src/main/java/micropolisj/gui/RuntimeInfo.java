package micropolisj.gui;

/** The Java runtime and operating system the game runs on. */
record RuntimeInfo(String javaVersion, String javaVendor, String operatingSystem) {

  static RuntimeInfo current() {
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
