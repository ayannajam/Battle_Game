package abilities;

import model.Character;

/**
 * Abstract base for all abilities.
 * Demonstrates: ABSTRACTION (abstract activate), POLYMORPHISM (each subclass behaves differently)
 */
public abstract class Ability {

    public enum TargetType { ENEMY, SELF, ALL_ENEMIES, ALL_ALLIES }

    private final String name;
    private final int manaCost;
    private final String description;
    private final TargetType targetType;
    private int cooldown;
    private int currentCooldown;

    public Ability(String name, int manaCost, String description, TargetType targetType, int cooldown) {
        this.name           = name;
        this.manaCost       = manaCost;
        this.description    = description;
        this.targetType     = targetType;
        this.cooldown       = cooldown;
        this.currentCooldown = 0;
    }

    /**
     * Core behavior — each subclass implements differently (Polymorphism).
     * Returns a log message describing what happened.
     */
    public abstract String activate(Character user, Character target);

    public boolean use(Character user, Character target) {
        if (currentCooldown > 0) {
            System.out.printf("  %s is on cooldown for %d more turn(s)!%n", name, currentCooldown);
            return false;
        }
        if (!user.spendMana(manaCost)) return false;

        System.out.println("  >> " + activate(user, target));
        currentCooldown = cooldown;
        return true;
    }

    public void tickCooldown() {
        if (currentCooldown > 0) currentCooldown--;
    }

    public boolean isReady()       { return currentCooldown == 0; }
    public String getName()        { return name; }
    public int    getManaCost()    { return manaCost; }
    public String getDescription() { return description; }
    public TargetType getTargetType() { return targetType; }
    public int getCurrentCooldown() { return currentCooldown; }

    @Override
    public String toString() {
        String cdText = currentCooldown > 0 ? " [CD:" + currentCooldown + "]" : "";
        return String.format("%-16s | MP:%2d | %s%s", name, manaCost, description, cdText);
    }
}
