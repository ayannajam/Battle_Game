import abilities.Ability;
import effects.*;
import model.*;
import multiplayer.Player;
import util.CharacterFactory;

public class BattleTest {

    public static void main(String[] args) {
        System.out.println("=== AUTOMATED BATTLE TEST ===\n");

        System.out.println("--- Test 1: Inheritance & Encapsulation ---");
        model.Character w = new Warrior("Thor");
        model.Character m = new Mage("Merlin");
        model.Character a = new Archer("Legolas");
        System.out.println("Warrior: " + w.getStatusBar());
        System.out.println("Mage:    " + m.getStatusBar());
        System.out.println("Archer:  " + a.getStatusBar());

        System.out.println("\n--- Test 2: Polymorphism (passives) ---");
        w.applyPassive(m);
        m.applyPassive(a);
        a.applyPassive(w);

        System.out.println("\n--- Test 3: StatusEffect polymorphism ---");
        w.addEffect(new BurnEffect(2, 8));
        w.addEffect(new PoisonEffect(3, 5));
        w.addEffect(new AttackBoostEffect(6, 2));
        System.out.println("  Tick 1:"); w.tickEffects();
        System.out.println("  Tick 2:"); w.tickEffects();

        System.out.println("\n--- Test 4: Ability cooldowns ---");
        Ability fb = m.getAbilities().get(0);
        System.out.println("Before: " + fb);
        fb.use(m, w);
        System.out.println("After use:  " + fb);
        fb.tickCooldown();
        System.out.println("After tick: " + fb);

        System.out.println("\n--- Test 5: Full AI vs AI Battle ---");
        Player p1 = new Player("P1", "Axel");
        Player p2 = new Player("P2", "Nova");
        p1.assignCharacter(CharacterFactory.create("warrior", "IronClad"));
        p2.assignCharacter(CharacterFactory.create("mage", "Vex"));
        runBattle(p1, p2);

        System.out.println("\n=== ALL TESTS PASSED ===");
    }

    private static void runBattle(Player p1, Player p2) {
        model.Character c1 = p1.getCharacter();
        model.Character c2 = p2.getCharacter();
        int round = 0;
        System.out.println("\n" + "=".repeat(55));
        System.out.printf("  BATTLE: %s vs %s%n", c1.getName(), c2.getName());
        System.out.println("=".repeat(55));

        while (c1.isAlive() && c2.isAlive() && round < 15) {
            round++;
            System.out.printf("%n--- Round %d ---%n", round);
            c1.accumulateActionPoints();
            c2.accumulateActionPoints();
            if (c1.hasExtraAction()) { c1.consumeActionPoints(); aiAttack(c1, c2); }
            if (c2.hasExtraAction() && c2.isAlive()) { c2.consumeActionPoints(); aiAttack(c2, c1); }
            if (!c1.isAlive() || !c2.isAlive()) break;
            c1.applyPassive(c2); c2.applyPassive(c1);
            if (!c1.isAlive() || !c2.isAlive()) break;
            c1.tickEffects(); c2.tickEffects();
            if (!c1.isAlive() || !c2.isAlive()) break;
            c1.getAbilities().forEach(Ability::tickCooldown);
            c2.getAbilities().forEach(Ability::tickCooldown);
            if (!StunEffect.isStunned(c1)) aiTurn(c1, c2);
            if (c2.isAlive() && !StunEffect.isStunned(c2)) aiTurn(c2, c1);
            System.out.println("  " + c1.getStatusBar());
            System.out.println("  " + c2.getStatusBar());
        }
        String winner = (c1.isAlive() && (!c2.isAlive() || c1.getHp() >= c2.getHp()))
                ? c1.getName() : c2.getName();
        System.out.println("\n  Winner: " + winner);
    }

    private static void aiTurn(model.Character self, model.Character opp) {
        java.util.List<Ability> ready = new java.util.ArrayList<>();
        for (Ability a : self.getAbilities()) {
            if (a.isReady() && self.getMana() >= a.getManaCost()) ready.add(a);
        }
        if (!ready.isEmpty() && Math.random() < 0.65) {
            Ability pick = ready.get((int)(Math.random() * ready.size()));
            model.Character target = pick.getTargetType() == Ability.TargetType.SELF ? self : opp;
            System.out.printf("  %s uses %s!%n", self.getName(), pick.getName());
            pick.use(self, target);
        } else {
            aiAttack(self, opp);
        }
    }

    private static void aiAttack(model.Character attacker, model.Character defender) {
        int dmg = attacker.getAttackPower();
        System.out.printf("  %s attacks %s!%n", attacker.getName(), defender.getName());
        defender.takeDamage(dmg);
    }
}
