package micropolisj.gui.dialog;

import static micropolisj.gui.dialog.AboutWidgets.addTab;
import static micropolisj.gui.dialog.AboutWidgets.button;
import static micropolisj.gui.dialog.AboutWidgets.column;
import static micropolisj.gui.dialog.AboutWidgets.row;
import static micropolisj.gui.dialog.AboutWidgets.stack;
import static micropolisj.gui.dialog.AboutWidgets.text;
import static micropolisj.gui.text.GuiStrings.STRINGS;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import micropolisj.gui.platform.AppIcon;
import micropolisj.gui.platform.Browser;
import micropolisj.gui.platform.BuildInfo;
import micropolisj.gui.platform.RuntimeInfo;

/** The content of the About dialog: version, links, credits and licenses. */
final class AboutPanel extends JPanel {
  private static final long serialVersionUID = 1L;

  private static final String REPOSITORY = "https://github.com/dheid/micropolis";
  private static final int GAP = 8;
  private static final float TITLE_GROWTH = 1.5f;

  private final String report;
  private final Browser browser;
  private final Consumer<String> clipboard;
  private final JButton closeButton;
  private final JLabel copied = new JLabel(" ");
  private final JTextArea address = text("");

  AboutPanel(
      BuildInfo build,
      RuntimeInfo runtime,
      Browser browser,
      Consumer<String> clipboard,
      Runnable onClose) {
    super(new BorderLayout(GAP, GAP));
    report = describe(build, runtime);
    this.browser = browser;
    this.clipboard = clipboard;
    setBorder(BorderFactory.createEmptyBorder(2 * GAP, 2 * GAP, GAP, 2 * GAP));

    closeButton = button("about.close");
    closeButton.addActionListener(evt -> onClose.run());
    JPanel footer = new JPanel(new FlowLayout(FlowLayout.TRAILING, 0, 0));
    footer.add(closeButton);

    add(header(build, runtime), BorderLayout.PAGE_START);
    add(tabs(), BorderLayout.CENTER);
    add(footer, BorderLayout.PAGE_END);
  }

  /** The dialog's default button. */
  JButton getCloseButton() {
    return closeButton;
  }

  private JComponent header(BuildInfo build, RuntimeInfo runtime) {
    JLabel title = new JLabel(STRINGS.getString("PRODUCT"));
    Font font = title.getFont();
    title.setFont(font.deriveFont(Font.BOLD, font.getSize2D() * TITLE_GROWTH));

    JTextArea version =
        text(
            format("about.version", shown(build.version()), shown(build.build()))
                + "\n"
                + format("about.java", runtime.javaVersion(), runtime.javaVendor()));

    JButton copy = button("about.copy");
    copy.addActionListener(evt -> {
      clipboard.accept(report);
      copied.setText(STRINGS.getString("about.copied"));
    });

    JPanel details = column();
    stack(details, title, version, row(copy, copied), text(STRINGS.getString("about.copyright")));

    JPanel header = new JPanel(new BorderLayout(2 * GAP, 0));
    JLabel icon = new JLabel(AppIcon.dialogIcon());
    icon.setVerticalAlignment(JLabel.TOP);
    header.add(icon, BorderLayout.LINE_START);
    header.add(details, BorderLayout.CENTER);
    return header;
  }

  private JComponent tabs() {
    JTabbedPane tabs = new JTabbedPane();
    addTab(tabs, "about.tab.info", info());
    addTab(tabs, "about.tab.credits", text(STRINGS.getString("about.credits")));
    addTab(
        tabs,
        "about.tab.licenses",
        text(STRINGS.getString("about.license_notice") + "\n\n" + license()));
    return tabs;
  }

  private JComponent info() {
    address.setVisible(false);
    JPanel info = column();
    stack(
        info,
        text(STRINGS.getString("about.privacy")),
        text(STRINGS.getString("about.accessibility")),
        row(
            link("about.link.project", REPOSITORY + "#readme"),
            link("about.link.source", REPOSITORY)),
        row(
            link("about.link.issues", REPOSITORY + "/issues/new/choose"),
            link("about.link.releases", REPOSITORY + "/releases")),
        address);
    // at the top of the tab, each part only as high as it needs
    JPanel top = new JPanel(new BorderLayout());
    top.add(info, BorderLayout.PAGE_START);
    return top;
  }

  private JButton link(String key, String target) {
    String label = STRINGS.getString(key);
    JButton link = button(key);
    link.setText(label + " ↗");
    link.getAccessibleContext().setAccessibleName(format("about.opens_browser", label));
    link.setToolTipText(target);
    link.addActionListener(evt -> open(target));
    return link;
  }

  private void open(String target) {
    if (browser.open(URI.create(target))) {
      address.setVisible(false);
      return;
    }
    address.setText(STRINGS.getString("about.no_browser") + "\n" + target);
    address.setVisible(true);
    address.requestFocusInWindow();
    address.select(address.getText().length() - target.length(), address.getText().length());
    revalidate();
  }

  /** English on purpose: it is pasted into issues of the project. */
  private static String describe(BuildInfo build, RuntimeInfo runtime) {
    return STRINGS.getString("PRODUCT")
        + " "
        + build.version()
        + " (build "
        + build.build()
        + ")\nJava "
        + runtime.javaVersion()
        + ", "
        + runtime.javaVendor()
        + "\n"
        + runtime.operatingSystem();
  }

  private static String shown(String value) {
    return BuildInfo.UNKNOWN.equals(value) ? STRINGS.getString("about.unknown") : value;
  }

  private static String license() {
    try (InputStream in =
        Objects.requireNonNull(AboutPanel.class.getResourceAsStream("/LICENSE"), "/LICENSE")) {
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the license text", e);
    }
  }

  private static String format(String key, Object... arguments) {
    return MessageFormat.format(STRINGS.getString(key), arguments);
  }
}
