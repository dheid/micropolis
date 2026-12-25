package micropolisj.presentation.client.score.online;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import java.security.KeyPair;
import java.security.PublicKey;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import tools.jackson.databind.json.JsonMapper;

/** Files that the server may hand out and that are no list, although some are signed. */
class ListSignatureRefusalTest {

  private static final KeyPair SIGNER = Keys.pair();

  private static final String PATH = "status/11111111-1111-1111-1111-111111111111.json";

  static Stream<String> files() {
    return Stream.of(
        "",
        "null",
        "[]",
        "{\"content\":\"{}\"}",
        "{\"content\":\"{}\",\"signature\":\"***\"}",
        "{\"content\":\"{}\",\"signature\":\"AAAA\"}",
        "{\"content\":1,\"signature\":\"AAAA\"}",
        "{\"content\":\"{}\",\"signature\":\"AAAA\",\"more\":1}",
        signed("no JSON"),
        signed("null"),
        signed("{}"),
        signed("{\"path\":1}"),
        signed("{\"path\":\"other\"}"),
        signed("{\"path\":\"" + PATH + "\"}{}"),
        signed("{\"path\":\"other\",\"path\":\"" + PATH + "\"}"));
  }

  private static String signed(String content) {
    return JsonMapper.shared().writeValueAsString(ListSignature.sign(content, SIGNER.getPrivate()));
  }

  @ParameterizedTest
  @MethodSource("files")
  void refusesWithoutFailing(String file) {
    List<PublicKey> keys = List.of(SIGNER.getPublic());

    assertThat(ListSignature.open(file.getBytes(UTF_8), PATH, keys)).isEmpty();
  }
}
