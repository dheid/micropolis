package micropolisj.presentation.client.score.reading;

import java.util.BitSet;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.function.BooleanSupplier;
import java.util.function.IntFunction;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.online.ListPage;
import micropolisj.presentation.client.score.online.ListRow;
import org.jspecify.annotations.Nullable;

/** The pages of one list that are taken from the shelf as far as they are needed. */
@RequiredArgsConstructor
final class LoadedPages {

  static final int PAGE_SIZE = 100;

  private static final int FIRST_PAGE = 1;

  private final ListShelf shelf;
  private final IntFunction<ListFile<ListPage>> files;
  private final BooleanSupplier ask;
  private final int pages;
  private final BitSet taken = new BitSet();

  /** The entries of the taken pages by their ranks. */
  @Getter private final NavigableMap<Integer, ListRow> rows = new TreeMap<>();

  /** Why one of the pages is not the newest, {@code null} if none failed. */
  @Getter private @Nullable ListProblem problem;

  /** Whether one of the pages has to be asked for. */
  @Getter private boolean due;

  /** Takes the page with that number, from 1, if the list has it and it is not there yet. */
  void load(int number) {
    if (number < FIRST_PAGE || number > pages || taken.get(number)) {
      return;
    }
    taken.set(number);
    Shelved<ListPage> page = shelf.take(files.apply(number), ask.getAsBoolean());
    ListPage content = page.content();
    if (content != null) {
      content.entries().forEach(row -> rows.put(row.rank(), row));
    }
    problem = problem == null ? page.problem() : problem;
    due |= page.due();
  }

  /** Takes the page on which the entry of that rank is. */
  void loadRank(int rank) {
    if (rank >= FIRST_PAGE) {
      load((rank - 1) / PAGE_SIZE + 1);
    }
  }
}
