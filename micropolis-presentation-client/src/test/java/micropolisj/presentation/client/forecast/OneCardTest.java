package micropolisj.presentation.client.forecast;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.presentation.client.query.ZoneAnswer;
import micropolisj.presentation.client.query.ZoneDistrict;
import micropolisj.presentation.client.query.ZoneQueryBoard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Only one of the cards of the query and the forecast is open at a time. */
class OneCardTest {
  private final PreviewedTown town = new PreviewedTown();
  private final ZoneQueryBoard queries = new ZoneQueryBoard();
  private final ZoneAnswer answer =
      new ZoneAnswer(
          1, 1, "Clear", List.of(), List.of(), List.of(), List.of(), "", ZoneDistrict.NONE);

  @BeforeEach
  void connect() {
    OneCard.between(town.getPreviews(), queries);
  }

  @Test
  void aForecastClosesTheAnswerOfAQuery() {
    queries.show(answer);
    town.previewsAPoliceStation();

    assertThat(queries.answer()).isEmpty();
  }

  @Test
  void aQueryClosesTheForecast() {
    town.previewsAPoliceStation();
    queries.show(answer);

    assertThat(town.getPreviews().getState()).isEqualTo(new NoPreview());
  }
}
