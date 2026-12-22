package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.STRING;

import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.query.ZoneAnswer;
import org.junit.jupiter.api.Test;

/** Every way to query a city hall opens the evaluation. */
class CityHallQueryTest {
  private final QueryWaysFixture fixture = new QueryWaysFixture();
  private final ToolController tools = fixture.getTools();
  private final int x = QueryWaysFixture.HALL.getX();
  private final int y = QueryWaysFixture.HALL.getY();

  @Test
  void opensWithTheHeldOrRightButtonQuery() {
    tools.query(QueryWaysFixture.HALL);

    assertThat(fixture.getShown()).isEqualTo(1);
  }

  // the left button and the keyboard cursor both begin a stroke of the query tool
  @Test
  void opensWithTheQueryTool() {
    tools.setTool(MicropolisTool.QUERY);
    tools.beginAt(x, y);

    assertThat(fixture.getShown()).isEqualTo(1);
  }

  @Test
  void opensWhenTheQueryToolIsDraggedOntoIt() {
    tools.setTool(MicropolisTool.QUERY);
    tools.beginAt(x - 1, y);
    tools.drawTo(x, y);

    assertThat(fixture.getShown()).isEqualTo(1);
  }

  @Test
  void leavesTheEvaluationAloneElsewhere() {
    tools.query(QueryWaysFixture.LAND);

    assertThat(fixture.getShown()).isZero();
  }

  @Test
  void leavesTheEvaluationAloneWithoutTheRule() {
    fixture.switchRuleOff();
    tools.query(QueryWaysFixture.HALL);

    assertThat(fixture.getShown()).isZero();
  }

  @Test
  void stillShowsTheCardAndSaysThatTheEvaluationWasOpened() {
    tools.query(QueryWaysFixture.HALL);

    assertThat(fixture.getBoard().answer())
        .get()
        .extracting(ZoneAnswer::spoken, STRING)
        .contains("The evaluation was opened.");
  }
}
