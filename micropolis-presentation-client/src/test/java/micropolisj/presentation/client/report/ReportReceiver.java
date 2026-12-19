package micropolisj.presentation.client.report;

import static java.nio.charset.StandardCharsets.US_ASCII;
import static micropolisj.presentation.client.report.IssueFixture.report;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import lombok.Getter;

/** A report server inside the test, on the loopback interface, that answers with one status. */
final class ReportReceiver implements AutoCloseable {

  private static final int NO_BODY = -1;

  @Getter private final List<String> received = new ArrayList<>();
  private final HttpServer server;
  private final int status;

  ReportReceiver(int status) throws IOException {
    this.status = status;
    server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    server.createContext("/", this::answer);
    server.start();
  }

  private void answer(HttpExchange exchange) throws IOException {
    received.add(
        exchange.getRequestMethod()
            + " "
            + exchange.getRequestHeaders().getFirst("X-Micropolis-Report")
            + " "
            + new String(exchange.getRequestBody().readAllBytes(), US_ASCII));
    exchange.sendResponseHeaders(status, NO_BODY);
    exchange.close();
  }

  /** Sends a report with the service of the game and returns its answer. */
  boolean deliver(String replyTo, ReportFile... files) {
    Properties system = new Properties();
    InetSocketAddress address = server.getAddress();
    system.setProperty(
        HttpReportService.ADDRESS_PROPERTY,
        "http://" + address.getHostString() + ":" + address.getPort());
    return HttpReportService.ofGame(system)
        .deliver(new ReportParcel(report("no power", ""), replyTo, List.of(files)));
  }

  @Override
  public void close() {
    server.stop(0);
  }
}
