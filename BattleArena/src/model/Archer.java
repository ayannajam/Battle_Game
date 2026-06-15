 package model;

import abilities.AbilityBook;

/**
 * Archer — balanced, high speed (gets extra actions most often).
 * Passive: "Quick Reflexes" — bonus basic attack when speed advantage.
 */
public class Archer extends Character {

    public Archer(String name) {
        super(name,
            /* maxHp   */ 110,
            /* maxMana */ 80,
            /* atk     */ 25,
            /* def     */ 7,
            /* speed   */ 18);
    }

    @Override
    protected void initAbilities() {
        abilities.add(new AbilityBook.PiercingShot());
        abilities.add(new AbilityBook.PoisonArrow());
        abilities.add(new AbilityBook.Evade());
    }

    @Override
    public String getPassiveName() { return "Quick Reflexes"; }

    @Override
    public void applyPassive(Character target) {
        // Archer deals a free small shot if they have speed advantage
        if (target != null && getSpeed() > target.getSpeed()) {
            int dmg = (int)(getAttackPower() * 0.4);
            System.out.printf("  [PASSIVE] %s's Quick Reflexes fires a free shot at %s!%n",
                    getName(), target.getName());
            target.takeDamage(dmg);
        }
    }

    @Override
    public String getClassDescription() {
        return "Swift ranged fighter. Highest speed — earns extra actions. Passive: Quick Reflexes (free shot with speed advantage).";
    }
}
