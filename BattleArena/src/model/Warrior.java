package model;

import abilities.AbilityBook;
import effects.AttackBoostEffect;

/**
 * Warrior — melee bruiser, high HP and DEF, low speed.
 * Passive: "Iron Will" — heals 5% maxHP at round start if below 40%.
 * Demonstrates: INHERITANCE from Character.
 */
public class Warrior extends Character {

    public Warrior(String name) {
        super(name,
            /* maxHp   */ 150,
            /* maxMana */ 60,
            /* atk     */ 22,
            /* def     */ 12,
            /* speed   */ 8);
    }

    @Override
    protected void initAbilities() {
        abilities.add(new AbilityBook.HeavyStrike());
        abilities.add(new AbilityBook.ShieldBash());
        abilities.add(new AbilityBook.BattleCry());
    }

    @Override
    public String getPassiveName() { return "Iron Will"; }

    @Override
    public void applyPassive(Character target) {
        // Warrior heals self if critically low — target arg unused here
        if ((double) getHp() / getMaxHp() < 0.40) {
            int healAmount = (int)(getMaxHp() * 0.05);
            System.out.printf("  [PASSIVE] %s's Iron Will kicks in — self-heals %d!%n",
                    getName(), healAmount);
            heal(healAmount);
        }
    }

    @Override
    public String getClassDescription() {
        return "Armored melee fighter. High HP and DEF. Passive: Iron Will (self-heal below 40%% HP).";
    }
}
