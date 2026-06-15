package engine;

import abilities.Ability;
import effects.StunEffect;
import model.Character;
import multiplayer.Player;

import java.util.*;

/**
 * BattleEngine — orchestrates a full battle between two players.
 *
 * Turn-based: each round both players pick an action (ability or basic attack).
 * Real-time element: speed determines action point accumulation — faster characters
 *   earn bonus "extra actions" mid-round (acting before the opponent in round resolution).
 *
 * Demonstrates: POLYMORPHISM — calls character.applyPassive(), ability.activate(), effect.apply()
 *   without knowing the concrete type. Each resolves to the right subclass behavior.
 */
public class BattleEngine {

    private static final int MAX_ROUNDS = 20;
    private final Random rng = new Random();

    private final Player p1;
    private final Player p2;
    private int round;
    private final Scanner scanner;
    private final boolean aiMode; // if true, p2 is controlled by simple AI

    public BattleEngine(Player p1, Player p2, boolean aiMode) {
        this.p1      = p1;
        this.p2      = p2;
        this.round   = 0;
        this.scanner = new Scanner(System.in);
        this.aiMode  = aiMode;
    }

    public Player run() {
        System.out.println("\n" + "=".repeat(60));
        System.out.printf("  ⚔  BATTLE START: %s  vs  %s  ⚔%n",
                p1.getCharacter().getName(), p2.getCharacter().getName());
        System.out.println("=".repeat(60));

        while (round < MAX_ROUNDS) {
            round++;
            System.out.println("\n" + "─".repeat(60));
            System.out.printf("  ROUND %d%n", round);
            System.out.println("─".repeat(60));

            // Accumulate action points (real-time speed element)
            p1.getCharacter().accumulateActionPoints();
            p2.getCharacter().accumulateActionPoints();

            // Resolve extra actions for faster character BEFORE main turn
            resolveExtraActions(p1, p2);
            if (isBattleOver()) break;

            // Passives trigger at round start (polymorphic call)
            System.out.println("\n  [PASSIVES]");
            Character c1 = p1.getCharacter();
            Character c2 = p2.getCharacter();
            c1.applyPassive(c2);
            c2.applyPassive(c1);
            if (isBattleOver()) break;

            // Show status
            printStatus();

            // Tick status effects
            System.out.println("\n  [STATUS EFFECTS]");
            c1.tickEffects();
            c2.tickEffects();
            if (isBattleOver()) break;

            // Tick ability cooldowns
            c1.getAbilities().forEach(Ability::tickCooldown);
            c2.getAbilities().forEach(Ability::tickCooldown);

            // === PLAYER 1 TURN ===
            System.out.println("\n  [" + p1.getUsername().toUpperCase() + "'s TURN]");
            if (StunEffect.isStunned(c1)) {
                System.out.println("  " + c1.getName() + " is STUNNED and cannot act!");
            } else {
                performTurn(p1, c2, false);
            }
            if (isBattleOver()) break;

            // === PLAYER 2 TURN ===
            System.out.println("\n  [" + p2.getUsername().toUpperCase() + "'s TURN]");
            if (StunEffect.isStunned(c2)) {
                System.out.println("  " + c2.getName() + " is STUNNED and cannot act!");
            } else {
                if (aiMode) performAiTurn(p2, c1);
                else        performTurn(p2, c1, true);
            }
            if (isBattleOver()) break;
        }

        return declareWinner();
    }

    // ── EXTRA ACTIONS (real-time speed element) ───────────────────────────────

    private void resolveExtraActions(Player faster, Player slower) {
        Character cf = faster.getCharacter();
        Character cs = slower.getCharacter();

        // Check both — whoever stored enough AP gets to act first
        if (cf.hasExtraAction()) {
            cf.consumeActionPoints();
            System.out.printf("%n  [SPEED BONUS] %s acts first due to high speed!%n", cf.getName());
            performBasicAttack(cf, cs);
        }
        if (cs.hasExtraAction() && cs.isAlive()) {
            cs.consumeActionPoints();
            System.out.printf("  [SPEED BONUS] %s also gets a speed action!%n", cs.getName());
            performBasicAttack(cs, cf);
        }
    }

    // ── TURN LOGIC ────────────────────────────────────────────────────────────

    private void performTurn(Player player, Character opponent, boolean isP2) {
        Character self = player.getCharacter();
        System.out.println("\n  " + self.getStatusBar());
        System.out.println("\n  Choose action:");
        System.out.println("    [0] Basic Attack");

        List<Ability> abilities = self.getAbilities();
        for (int i = 0; i < abilities.size(); i++) {
            System.out.printf("    [%d] %s%n", i + 1, abilities.get(i));
        }

        int choice = readChoice(abilities.size());

        if (choice == 0) {
            performBasicAttack(self, opponent);
        } else {
            Ability chosen = abilities.get(choice - 1);
            boolean used = chosen.use(self, opponent);
            if (!used) {
                System.out.println("  Action failed — basic attack instead.");
                performBasicAttack(self, opponent);
            }
        }
    }

    private void performBasicAttack(Character attacker, Character defender) {
        boolean crit = Math.random() < 0.15;
        int dmg = crit
                ? (int)(attacker.getAttackPower() * 1.5)
                : attacker.getAttackPower();
        if (crit) System.out.println("  ★ CRITICAL HIT!");
        System.out.printf("  %s attacks %s for %d damage!%n",
                attacker.getName(), defender.getName(), dmg);
        defender.takeDamage(dmg);
    }

    // ── AI TURN ───────────────────────────────────────────────────────────────

    private void performAiTurn(Player ai, Character opponent) {
        Character self = ai.getCharacter();
        List<Ability> ready = new ArrayList<>();
        for (Ability a : self.getAbilities()) {
            if (a.isReady() && self.getMana() >= a.getManaCost()) ready.add(a);
        }

        // Priority: use ability if available, else basic attack
        if (!ready.isEmpty() && Math.random() < 0.70) {
            Ability pick = ready.get(rng.nextInt(ready.size()));
            Character target = pick.getTargetType() == Ability.TargetType.SELF ? self : opponent;
            System.out.printf("  %s uses %s!%n", self.getName(), pick.getName());
            pick.use(self, target);
        } else {
            performBasicAttack(self, opponent);
        }
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────

    private boolean isBattleOver() {
        return !p1.getCharacter().isAlive() || !p2.getCharacter().isAlive();
    }

    private Player declareWinner() {
        System.out.println("\n" + "=".repeat(60));
        Player winner, loser;
        if (!p1.getCharacter().isAlive()) {
            winner = p2; loser = p1;
        } else if (!p2.getCharacter().isAlive()) {
            winner = p1; loser = p2;
        } else {
            // Round limit — compare HP %
            double hp1 = (double) p1.getCharacter().getHp() / p1.getCharacter().getMaxHp();
            double hp2 = (double) p2.getCharacter().getHp() / p2.getCharacter().getMaxHp();
            winner = hp1 >= hp2 ? p1 : p2;
            loser  = winner == p1 ? p2 : p1;
            System.out.println("  Round limit reached — winner by HP %!");
        }
        winner.recordWin();
        loser.recordLoss();
        System.out.printf("  🏆  WINNER: %s (%s)  🏆%n",
                winner.getUsername(), winner.getCharacter().getName());
        System.out.println("=".repeat(60));
        System.out.println("\n  " + winner.getStats());
        System.out.println("  " + loser.getStats());
        return winner;
    }

    private void printStatus() {
        System.out.println();
        System.out.println("  " + p1.getCharacter().getStatusBar());
        System.out.println("  " + p2.getCharacter().getStatusBar());
    }

    private int readChoice(int maxAbility) {
        while (true) {
            System.out.print("  > ");
            try {
                int c = Integer.parseInt(scanner.nextLine().trim());
                if (c >= 0 && c <= maxAbility) return c;
            } catch (NumberFormatException ignored) {}
            System.out.println("  Invalid choice. Enter 0–" + maxAbility);
        }
    }
}
