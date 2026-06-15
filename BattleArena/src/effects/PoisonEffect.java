package effects;

import model.Character;

// ── POISON ────────────────────────────────────────────────────────────────────
public class PoisonEffect extends StatusEffect {
    private final int damagePerTurn;

    public PoisonEffect(int duration, int damagePerTurn) {
        super("Poison", duration, "☠");
        this.damagePerTurn = damagePerTurn;
    }

    @Override
    public void apply(Character target) {
        System.out.printf("  [POISON] %s takes %d poison damage!%n", target.getName(), damagePerTurn);
        target.takeDamage(damagePerTurn);
        tick();
    }
}
