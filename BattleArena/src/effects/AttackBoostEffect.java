package effects;

import model.Character;

// ── ATTACK BOOST ──────────────────────────────────────────────────────────────
public class AttackBoostEffect extends StatusEffect {
    private final int boost;
    private boolean applied = false;

    public AttackBoostEffect(int boost, int duration) {
        super("Attack Boost", duration, "⚔");
        this.boost = boost;
    }

    @Override
    public void apply(Character target) {
        if (!applied) {
            target.setAttackPower(target.getAttackPower() + boost);
            applied = true;
            System.out.printf("  [BOOST] %s's attack power increased by %d!%n", target.getName(), boost);
        }
        tick();
        if (isExpired()) {
            target.setAttackPower(target.getAttackPower() - boost);
            System.out.printf("  [BOOST] %s's attack boost faded.%n", target.getName());
        }
    }
}
