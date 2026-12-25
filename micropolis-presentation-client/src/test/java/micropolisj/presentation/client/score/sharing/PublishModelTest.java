package micropolisj.presentation.client.score.sharing;

import static micropolisj.presentation.client.score.sharing.Sharing.TEN_YEARS;
import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.RecordComponent;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Stream;
import micropolisj.presentation.client.score.listing.DetailRow;
import micropolisj.presentation.client.score.profile.GroupCode;
import micropolisj.presentation.client.score.publishing.ScoreParcel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What the dialog shows before anything is sent. */
class PublishModelTest {

  @TempDir private Path folder;

  private Sharing sharing;

  private PublishModel model;

  @BeforeEach
  void open() {
    sharing = new Sharing(folder);
    model = sharing.getShared().publishing(sharing.reached(TEN_YEARS, 1, 1554));
  }

  private String shown(String field) {
    return model.view().shown().stream()
        .filter(row -> row.field().equals(field))
        .map(ShownField::value)
        .findFirst()
        .orElseThrow();
  }

  /** A guard: a new field of the parcel must be named by the dialog. */
  @Test
  void namesEveryFieldThatIsSent() {
    sharing.getProfile().joinGroup(GroupCode.read("0123-4567-89AB-CDEF-P").orElseThrow());
    PublishView view = model.view();

    assertThat(
            Stream.concat(
                view.shown().stream().map(ShownField::field),
                view.alsoSent().stream().flatMap(sent -> sent.fields().stream())))
        .containsAll(
            Arrays.stream(ScoreParcel.class.getRecordComponents())
                .map(RecordComponent::getName)
                .toList());
  }

  @Test
  void showsTheValueAsOthersSeeIt() {
    assertThat(shown("value")).isEqualTo("1,554");
  }

  @Test
  void showsTheFactsOfTheRun() {
    assertThat(model.view().facts())
        .extracting(DetailRow::label)
        .containsExactly(
            "Population",
            "City Score",
            "Approval",
            "Disasters",
            "Funds",
            "Debt",
            "Tax Rate",
            "Random Disasters",
            "Aids");
  }

  @Test
  void showsNoCountryAtFirst() {
    assertThat(shown("country")).isEqualTo("Not Stated");
  }

  @Test
  void showsTheChosenCountry() {
    model.chooseCountry("DE");

    assertThat(shown("country")).isEqualTo("Germany");
  }

  @Test
  void forgetsTheCountryForNotStated() {
    model.chooseCountry("DE");
    model.chooseCountry("");

    assertThat(sharing.getProfile().country()).isEmpty();
  }

  @Test
  void rollsAnotherName() {
    String before = shown("name");

    model.anotherName();

    assertThat(shown("name")).isNotEqualTo(before);
  }

  @Test
  void canPublishAtFirst() {
    assertThat(model.view().canPublish()).isTrue();
  }
}
