package micropolisj.presentation.views.dialog;

import static micropolisj.presentation.client.text.GuiStrings.STRINGS;
import static micropolisj.presentation.views.dialog.AboutWidgets.addTab;
import static micropolisj.presentation.views.dialog.AboutWidgets.button;
import static micropolisj.presentation.views.dialog.AboutWidgets.column;
import static micropolisj.presentation.views.dialog.AboutWidgets.row;
import static micropolisj.presentation.views.dialog.AboutWidgets.stack;
import static micropolisj.presentation.views.dialog.AboutWidgets.text;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.net.URI;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.build.BuildInfo;
import micropolisj.presentation.client.text.LicenseText;
import micropolisj.presentation.client.text.ManualAddress;
import micropolisj.subsystem.platform.AppIcon;
import micropolisj.subsystem.platform.Browser;
import micropolisj.subsystem.platform.RuntimeInfo;
import micropolisj.subsystem.platform.Spacing;

/** The content of the About dialog: version, links, credits and licenses. */
final class AboutPanel extends JPanel {
  private static final long serialVersionUID = 1L;

  private static final String WEBSITE = "https://micropolis.daniel-heid.de";
  private static final String REPOSITORY = "https://github.com/dheid/micropolis";
  private static final int GAP = 8;

  private final String report;
  private final Browser browser;
  private final Consumer<String> clipboard;

  @Getter(AccessLevel.PACKAGE)
  private final JButton closeButton;

  private final JLabel copied = new JLabel(" ");
  private final JTextArea address = text("");

  AboutPanel(
      BuildInfo build,
      RuntimeInfo runtime,
      Browser browser,
      Consumer<String> clipboard,
      Runnable onClose) {
    super(new BorderLayout(Spacing.length(GAP), Spacing.length(GAP)));
    report = describe(build, runtime);
    this.browser = browser;
    this.clipboard = clipboard;
    setBorder(Spacing.border(2 * GAP, 2 * GAP, GAP, 2 * GAP));

    closeButton = button("about.close");
    closeButton.addActionListener(evt -> onClose.run());
    JPanel footer = new JPanel(new FlowLayout(FlowLayout.TRAILING, 0, 0));
    footer.add(closeButton);

    add(header(build, runtime), BorderLayout.PAGE_START);
    add(tabs(), BorderLayout.CENTER);
    add(footer, BorderLayout.PAGE_END);
  }

  private JComponent header(BuildInfo build, RuntimeInfo runtime) {
    JLabel title = new JLabel(STRINGS.getString("PRODUCT"));
    title.putClientProperty(FlatClientProperties.STYLE_CLASS, "h2");

    JTextArea version =
        text(
            format("about.version", shown(build.version()), shown(build.build()))
                + "\n"
                + format("about.java", runtime.javaVersion(), runtime.javaVendor())
                + " · "
                + runtime.operatingSystem());

    JButton copy = button("about.copy");
    copy.addActionListener(evt -> {
      clipboard.accept(report);
      copied.setText(STRINGS.getString("about.copied"));
    });

    JPanel details = column();
    stack(details, title, version, row(copy, copied), text(STRINGS.getString("about.copyright")));

    JPanel header = new JPanel(new BorderLayout(Spacing.length(2 * GAP), 0));
    JLabel icon = new JLabel(AppIcon.dialogIcon());
    icon.setVerticalAlignment(JLabel.TOP);
    header.add(icon, BorderLayout.LINE_START);
    header.add(details, BorderLayout.CENTER);
    return header;
  }

  private JComponent tabs() {
    JTabbedPane tabs = new JTabbedPane();
    addTab(tabs, "about.tab.info", info());
    addTab(
        tabs,
        "about.tab.credits",
        text(STRINGS.getString("about.credits") + "\n\n" + STRINGS.getString("about.trademark")));
    addTab(
        tabs,
        "about.tab.licenses",
        text(STRINGS.getString("about.license_notice") + "\n\n" + LicenseText.read()));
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
            link("about.link.website", WEBSITE),
            link("about.link.manual", ManualAddress.forLocale(Locale.getDefault()))),
        row(
            link("about.link.source", REPOSITORY),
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

  private static String format(String key, Object... arguments) {
    return MessageFormat.format(STRINGS.getString(key), arguments);
  }
}
