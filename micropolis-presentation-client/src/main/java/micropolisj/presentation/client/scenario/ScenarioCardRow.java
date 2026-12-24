package micropolisj.presentation.client.scenario;

/**
 * The card of the running scenario as texts and as the two places of its bar, for a front end that
 * only draws them.
 *
 * @param goal what the city must achieve, as a sentence
 * @param value where the city stands today
 * @param needed the target and the side of it that wins
 * @param time how long until the city is judged
 * @param verdict says that the goal is met today; empty while it is not
 * @param spoken everything above as one sentence for a screen reader
 * @param share how much of the bar the value of today fills, 0 to 1
 * @param mark where on the bar the target stands, 0 to 1
 * @param direction whether the bar wins by ending before the mark or beyond it
 */
public record ScenarioCardRow(
    String goal,
    String value,
    String needed,
    String time,
    String verdict,
    String spoken,
    float share,
    float mark,
    GoalDirection direction) {}
