package micropolisj.presentation.views.panel;

/** The contrast ratio of two colors as defined by WCAG 2.2. */
final class Contrast {

  private static final double LUMINANCE_OFFSET = 0.05;

  private Contrast() {}

  static double ratio(int first, int second) {
    double a = luminance(first);
    double b = luminance(second);
    return (Math.max(a, b) + LUMINANCE_OFFSET) / (Math.min(a, b) + LUMINANCE_OFFSET);
  }

  private static double luminance(int rgb) {
    return 0.2126 * linear((rgb >> 16) & 0xFF)
        + 0.7152 * linear((rgb >> 8) & 0xFF)
        + 0.0722 * linear(rgb & 0xFF);
  }

  private static double linear(int channel) {
    double c = channel / 255.0;
    return c <= 0.039_28 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
  }
}
