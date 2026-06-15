package effects;

import model.Character;

// ── BURN ─────────────────────────────────────────────────────────────────────
public class BurnEffect extends StatusEffect {
    private final int damagePerTurn;

    public BurnEffect(int duration, int damagePerTurn) {
        super("Burn", duration, "🔥");
        this.damagePerTurn = damagePerTurn;
    }

    @Override
    public void apply(Character target) {
        System.out.printf("  [BURN] %s takes %d fire damage!%n", target.getName(), damagePerTurn);
        target.takeDamage(damagePerTurn);
        tick();
    }
}
