# SC4003 IA Assignment 2

This project implements and tests `Panduga_Pranavi_Player` for the three-player
Iterated Prisoner's Dilemma tournament.

## Running The Tournament

From the project folder, run:

```bash
./run.sh
```

This compiles the Java files into `build/classes`, runs one tournament, and saves
the output in `tournament_results.txt`.

To run a fixed number of rounds and multiple tournament runs:

```bash
./run.sh 100 20
```

This runs 20 tournaments, with each match lasting 100 rounds. This is the command used for the results in the report.

The script format is:

```bash
./run.sh [rounds_per_match] [number_of_runs]
```

If `rounds_per_match` is omitted, the simulator uses a random match length between
90 and 110 rounds. If `number_of_runs` is omitted, it defaults to 1 run.

## Output

After running the tournament, open:

```bash
tournament_results.txt
```

The file contains:

- the settings used for the batch run,
- the score for every player combination in each run,
- the final ranking for each run,
- the average summary across all runs.

Generated `.class` files are placed in:

```bash
build/classes
```