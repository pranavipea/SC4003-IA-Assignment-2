public class Panduga_Pranavi_Player extends ThreePrisonersDilemma.Player {
    Panduga_Pranavi_Player(ThreePrisonersDilemma game) {
        game.super();
    }

    /*
     * Main strategy method: The player observes both opponents' past actions, classifies their behaviour,and then chooses whether to cooperate (0) or defect (1).
     */
    int selectAction(int n, int[] myHistory, int[] oppHistory1, int[] oppHistory2) {
        // Start cooperatively, as there is no history to judge opponents with.
        if (n < 1) return 0;

        // First classify each opponent using the same tests. These variables are yes/no labels that summarise opponent behaviour. "Never defected" means the opponent has only cooperated so far.
        boolean opp1NeverDefected = neverDefected(n, oppHistory1);
        boolean opp2NeverDefected = neverDefected(n, oppHistory2);

        // "Passive" means the opponent still cooperates even after our defections.
        boolean opp1Passive = isPassive(n, myHistory, oppHistory1);
        boolean opp2Passive = isPassive(n, myHistory, oppHistory2);

        // "Self-like" means the opponent appears to mirror or coordinate with us.
        boolean opp1SelfLike = isSelfLike(n, myHistory, oppHistory1);
        boolean opp2SelfLike = isSelfLike(n, myHistory, oppHistory2);

        // "Reactive" means the opponent usually cooperates but punishes our defections.
        boolean opp1Reactive = isReactiveCooperator(n, myHistory, oppHistory1);
        boolean opp2Reactive = isReactiveCooperator(n, myHistory, oppHistory2);

        // "Random-like" means the opponent defects at a mixed rate and switches often.
        boolean opp1Random = isRandomLike(n, oppHistory1);
        boolean opp2Random = isRandomLike(n, oppHistory2);

        // "Relentless" means the opponent defects very often or almost always.
        boolean opp1Relentless = isRelentless(n, oppHistory1);
        boolean opp2Relentless = isRelentless(n, oppHistory2);

        // "Recently hostile" means the opponent has defected often in recent rounds.
        boolean opp1Hostile = isRecentlyHostile(n, myHistory, oppHistory1);
        boolean opp2Hostile = isRecentlyHostile(n, myHistory, oppHistory2);

        //If both opponents defect almost always, cooperation is too costly.
        if (opp1Relentless && opp2Relentless) return 1;

        // If only one opponent is relentless, cooperate only when the other one is safe.
        if (opp1Relentless || opp2Relentless) {
            boolean otherNeverDefected = opp1Relentless ? opp2NeverDefected : opp1NeverDefected;
            boolean otherSelfLike = opp1Relentless ? opp2SelfLike : opp1SelfLike;
            if (otherNeverDefected || otherSelfLike) return 0;
            return 1;
        }

        // Probe very cooperative opponents with limited defections to see if they retaliate.
        if (shouldProbe(n, myHistory, opp1NeverDefected, opp2NeverDefected)) return 1;

        // Cooperate with opponents that appear to mirror or coordinate with our actions.
        if (opp1SelfLike || opp2SelfLike) return 0;

        // If both opponents stay passive after our probes, exploit with defection.
        if (opp1Passive && opp2Passive) return 1;

        // If one opponent is passive, defect unless the other opponent may punish us.
        if (opp1Passive || opp2Passive) {
            boolean otherReactive = opp1Passive ? opp2Reactive : opp1Reactive;
            if (otherReactive) return cautiousDefect(n);
            return 1;
        }

        // Random or recently hostile opponents are risky, so defect defensively.
        if (opp1Random || opp2Random) return 1;
        if (opp1Hostile || opp2Hostile) return 1;

        // Default to cooperation when there is no clear reason to defect.
        return 0;
    }

    // Defect occasionally when an opponent may retaliate, avoiding constant punishment.
    int cautiousDefect(int n) {
        return (n % 4 == 0) ? 1 : 0;
    }

    // Probe only twice, and only while both opponents have never defected.
    boolean shouldProbe(int n, int[] myHistory, boolean opp1NeverDefected, boolean opp2NeverDefected) {
        int probes = countDefections(myHistory, n);
        return probes < 2
                && n == 4 + probes * 5
                && opp1NeverDefected
                && opp2NeverDefected;
    }

    // True when the opponent has cooperated in every previous round.
    boolean neverDefected(int n, int[] history) {
        return countDefections(history, n) == 0;
    }

    // A passive opponent never defects, even after we have defected at least twice.
    boolean isPassive(int n, int[] myHistory, int[] oppHistory) {
        return countDefections(myHistory, n) >= 2 && neverDefected(n, oppHistory);
    }

    // A self-like opponent defects only together with us, not independently or as punishment.
    boolean isSelfLike(int n, int[] myHistory, int[] oppHistory) {
        return countSimultaneousDefections(n, myHistory, oppHistory) > 0
                && countLoneDefections(n, myHistory, oppHistory) == 0
                && countResponseDefections(n, myHistory, oppHistory) == 0;
    }

    // A reactive cooperator mainly cooperates, but sometimes retaliates after our defections.
    boolean isReactiveCooperator(int n, int[] myHistory, int[] oppHistory) {
        int defects = countDefections(oppHistory, n);
        return countResponseDefections(n, myHistory, oppHistory) > 0
                && defects * 3 <= n;
    }

    // Random-like opponents defect at a mixed rate and switch actions frequently.
    boolean isRandomLike(int n, int[] oppHistory) {
        int defects = countDefections(oppHistory, n);
        return n >= 12
                && defects * 10 >= 3 * n
                && defects * 10 <= 7 * n
                && countSwitches(n, oppHistory) >= n / 4;
    }

    // Relentless opponents defect almost all the time, or almost all recent rounds.
    boolean isRelentless(int n, int[] oppHistory) {
        int defects = countDefections(oppHistory, n);
        int window = Math.min(8, n);
        int recentDefects = countRecentDefections(n, oppHistory, window);
        return (n >= 1 && defects == n)
                || (n >= 4 && (defects * 4 >= 3 * n
                || recentDefects >= Math.max(3, window - 1)));
    }

    // Recent hostility catches opponents that became aggressive in the latest window.
    boolean isRecentlyHostile(int n, int[] myHistory, int[] oppHistory) {
        int window = Math.min(8, n);
        int recentDefects = countRecentDefections(n, oppHistory, window);
        return n >= 8
                && recentDefects * 2 > window
                && !isReactiveCooperator(n, myHistory, oppHistory);
    }

    // Count total defections in a history array.
    int countDefections(int[] history, int n) {
        int defects = 0;
        for (int i = 0; i < n; i++) {
            if (history[i] == 1) defects++;
        }
        return defects;
    }

    // Count defections in only the latest fixed-size window.
    int countRecentDefections(int n, int[] history, int window) {
        int defects = 0;
        for (int i = n - window; i < n; i++) {
            if (history[i] == 1) defects++;
        }
        return defects;
    }

    // Count rounds where both this player and the opponent defected together.
    int countSimultaneousDefections(int n, int[] myHistory, int[] oppHistory) {
        int defects = 0;
        for (int i = 0; i < n; i++) {
            if (myHistory[i] == 1 && oppHistory[i] == 1) defects++;
        }
        return defects;
    }

    // Count rounds where the opponent defected while this player cooperated.
    int countLoneDefections(int n, int[] myHistory, int[] oppHistory) {
        int defects = 0;
        for (int i = 0; i < n; i++) {
            if (myHistory[i] == 0 && oppHistory[i] == 1) defects++;
        }
        return defects;
    }

    // Count opponent defections that happened immediately after this player defected.
    int countResponseDefections(int n, int[] myHistory, int[] oppHistory) {
        int defects = 0;
        for (int i = 1; i < n; i++) {
            if (myHistory[i - 1] == 1 && oppHistory[i] == 1) defects++;
        }
        return defects;
    }

    // Count how often an opponent changes between cooperation and defection.
    int countSwitches(int n, int[] history) {
        int switches = 0;
        for (int i = 1; i < n; i++) {
            if (history[i] != history[i - 1]) switches++;
        }
        return switches;
    }
}
