package model;

import abilities.AbilityBook;

/**
 * Mage — high burst damage, low HP and DEF, medium speed.
 * Passive: "Mana Shield" — restores 8 mana each round start.
 */
public class Mage extends Character {

    public Mage(String name) {
        super(name,
            /* maxHp   */ 90,
            /* maxMana */ 120,
            /* atk     */ 30,
            /* def     */ 4,
            /* speed   */ 12);
    }

    @Override
    protected void initAbilities() {
        abilities.add(new AbilityBook.Fireball());
        abilities.add(new AbilityBook.FrostBolt());
        abilities.add(new AbilityBook.Arcane());
    }

    @Override
    public String getPassiveName() { return "Mana Flow"; }

    @Override
    public void applyPassive(Character target) {
        restoreMana(8);
        System.out.printf("  [PASSIVE] %s's Mana Flow restores 8 MP!%n", getName());
    }

    @Override
    public String getClassDescription() {
        return "Powerful spellcaster. High damage, fragile defense. Passive: Mana Flow (+8 MP/round).";
    }
}
