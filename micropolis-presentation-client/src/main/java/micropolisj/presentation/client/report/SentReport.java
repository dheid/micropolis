package micropolisj.presentation.client.report;

import java.net.URI;
import java.nio.file.Path;
import java.util.Optional;

/**
 * What became of a report.
 *
 * @param address the address of the filled-in form
 * @param folder where the report and its files were saved, empty if that failed
 * @param browserOpened whether a browser started
 */
public record SentReport(URI address, Optional<Path> folder, boolean browserOpened) {}
