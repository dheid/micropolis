# The tutorial

The lessons are data in `micropolisj.presentation.client.tutorial.lesson` (module `micropolis-presentation-client`):
steps with text keys and conditions, listed in `LessonCatalog`. All of them run in the modern mode with all its rules.

|        Lesson         |             City             |         What is wrong at the start         |
|-----------------------|------------------------------|--------------------------------------------|
| Getting Started       | founded on a fixed map       | nothing is built yet                       |
| Money                 | `tutorial/money.checkpoint`  | a year costs more than the taxes bring in  |
| Safety                | `tutorial/safety.checkpoint` | crime, and homes without fire cover        |
| Pollution and Traffic | `tutorial/smog.checkpoint`   | coal plants beside homes, one road to work |

## The cities of the lessons

Playtest scripts build them ([PLAYTESTING.md](PLAYTESTING.md)) on the terrain sketch
`micropolis-presentation-playtest/src/test/resources/tutorial/terrain.txt`, one script per city beside it. The game
ships each city as a checkpoint ([SAVE_FORMAT.md](SAVE_FORMAT.md#timeline-file)) of the moment its problems show,
two years after the script, because a city file holds neither the overlays nor the evaluation: starting a lesson so
simulates nothing. The game restores the checkpoint and sets the modern mode again, so that rules added later are on
too (`LessonCityFile`). The checkpoint also holds the seed of chance, so every player finds the same town.

`TutorialShippedCitiesTest` builds each city by its script, lets it run the two years and fails when the shipped one
differs. It always writes the fresh checkpoint to `micropolis-presentation-playtest/build/tutorial/`, so after a
change to a script, or to the simulation:

```bash
./gradlew :micropolis-presentation-playtest:test --tests '*TutorialShippedCitiesTest'
cp micropolis-presentation-playtest/build/tutorial/*.checkpoint micropolis-presentation-client/src/main/resources/tutorial/
```

## Changing a lesson

- A condition reads the city as it is now, not the yearly evaluation, which praises a solved problem late.
- A step that the player has to solve must not complete on its own, however long the player reads:
  `UnsolvedStepsTest` leaves each one alone for ten years with two seeds, and where waiting would not show the
  fault within that time, a test of the condition does (`SafetyConditionsTest`, `MoneyStepsTest`). A number that moves
  with who lives in a town, as crime does, therefore needs a second condition that only the player can meet, and money
  counts what the chosen funds ask for, not what a town without money still pays.
- Every way a text names has a test that takes it and sees the step complete (`*WaysTest`). Do not name a way that the
  engine does not carry.
- The texts follow the [rules for the words of a lesson](UI_GUIDELINES.md#interface-rules), in all locales
  (`LessonTextsTest`).

