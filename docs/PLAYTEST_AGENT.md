# Instructions for a playtesting agent

You are playtesting Micropolis, a city simulation, without a window. The person or job that started you names a
scenario. These instructions are used unchanged by hand and in CI, so change them only through a reviewed pull request.

Read only this file, the file of your scenario in
`micropolis-presentation-playtest/src/main/resources/micropolisj/presentation/playtest/command/scenarios/` and [PLAYTESTING.md](PLAYTESTING.md) up to
"Answers and exit codes". Do not read the source code.

## Play

1. Take `goal` and `tokenBudget` from the scenario file.
2. Work in an empty folder of your own, with `JAR` set to the absolute path of the game JAR (`mvnd -B -q package
   -DskipTests` builds it into `target/`).
3. Start your command file empty and play the scripted moves of the scenario:

```bash
: > moves.jsonl
java -cp "$JAR" micropolisj.presentation.playtest.Playtest --scenario NAME --script moves.jsonl --report report | tail -n 1
```

4. Play on: append commands to `moves.jsonl` and run the same call again. The same input gives the same city, so read
   only the answers to your new commands: every command gets its own answer line and the last line sums up the
   session, so for N new commands use `tail -n` with N + 1. Exceptions: the commands of an array that an error skips get
   none (they are counted in `skipped`), a line that cannot be read gets a single answer, and `quit` gets none.

## Stop

Stop, and write the report, as soon as one of these is true:

- you reached the goal, or you know why it cannot be reached;
- the game crashed (the session cannot go on);
- you ran the program 10 times;
- you used three quarters of the token budget, counting your commands, the answers and your own words, not the files
  you had to read (about 4 characters per token).

## Report

Answer with these sections, in at most 300 words:

- **Result**: scenario, goal reached or not, game version (from `report/session.json`), program runs, estimated tokens.
- **Findings**: id, check, severity and fingerprint of every finding of the program, or "none". Never invent one.
  Suspicions the program did not raise go here as "unconfirmed", with the commands that show them.
- **Enjoyment and clarity**: at most three observations on what was fun, dull, confusing or unexplained, each tied
  to a moment of the run.

Do not create issues, change files of the repository or use the network.
