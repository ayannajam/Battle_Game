package effects;

import model.Character;

// ── STUN ──────────────────────────────────────────────────────────────────────
public class StunEffect extends StatusEffect {

    public StunEffect(int duration) {
        super("Stun", duration, "⚡");
    }

    @Override
    public void apply(Character target) {
        // Stun is checked by BattleEngine — this just ticks it down
        tick();
    }

    /** BattleEngine checks this to skip the character's action. */
    public static boolean isStunned(Character c) {
        return c.getActiveEffects().stream()
                .anyMatch(e -> e.getName().contains("Stun"));
    }
}
