#!/usr/bin/env bash
set -euo pipefail

BUILD_DIR="build/classes"
RESULTS_FILE="tournament_results.txt"
ROUNDS="${1:-}"
RUNS="${2:-1}"
LOG_ROUNDS="${3:-true}"
SUMMARY_FILE="$BUILD_DIR/tournament_summaries.txt"

mkdir -p "$BUILD_DIR"
rm -f "$BUILD_DIR"/*.class
rm -f "$BUILD_DIR"/run_*.txt
javac -d "$BUILD_DIR" ThreePrisonersDilemma.java Panduga_Pranavi_Player.java

: > "$RESULTS_FILE"
: > "$SUMMARY_FILE"

{
    echo "Tournament batch results"
    echo "Runs: $RUNS"
    if [ -n "$ROUNDS" ]; then
        echo "Rounds per match: $ROUNDS"
    else
        echo "Rounds per match: random between 90 and 110"
    fi
    echo "Round logs: $LOG_ROUNDS"
    echo
} >> "$RESULTS_FILE"

for run in $(seq 1 "$RUNS"); do
    RUN_OUTPUT_FILE="$BUILD_DIR/run_${run}.txt"

    echo "==================== Run $run ====================" >> "$RESULTS_FILE"
    echo >> "$RESULTS_FILE"

    if [ -n "$ROUNDS" ]; then
        java -cp "$BUILD_DIR" ThreePrisonersDilemma "$ROUNDS" "$LOG_ROUNDS" > "$RUN_OUTPUT_FILE"
    else
        java -cp "$BUILD_DIR" ThreePrisonersDilemma -1 "$LOG_ROUNDS" > "$RUN_OUTPUT_FILE"
    fi

    cat "$RUN_OUTPUT_FILE" >> "$RESULTS_FILE"
    echo >> "$RESULTS_FILE"
    awk '/Tournament Results/{flag=1; next} flag && NF{print}' "$RUN_OUTPUT_FILE" \
        >> "$SUMMARY_FILE"
done

{
    echo "==================== Average Summary ===================="
    echo
    awk -F'[: ]+' '
        {
            score = $(NF - 1)
            sum[$1] += score
            count[$1]++
        }
        END {
            for (player in sum)
                printf "%s: %.4f points over %d runs\n", player, sum[player] / count[player], count[player]
        }
    ' "$SUMMARY_FILE" | sort -k2 -nr
} >> "$RESULTS_FILE"

echo "Tournament results saved to $RESULTS_FILE"
echo "Generated class files are in $BUILD_DIR"
