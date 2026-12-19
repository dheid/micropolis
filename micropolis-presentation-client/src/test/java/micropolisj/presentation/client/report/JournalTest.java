package micropolisj.presentation.client.report;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class JournalTest {

  private final Journal journal = new Journal(2);

  @Test
  void startsEmpty() {
    assertThat(journal.text()).isEmpty();
  }

  @Test
  void keepsOnlyTheLastLines() {
    journal.note("a");
    journal.note("b");
    journal.note("c");

    assertThat(journal.text()).isEqualTo("b\nc");
  }
}
