package model;

import abilities.Ability;
import effects.StatusEffect;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class for all playable characters.
 * Demonstrates: ABSTRACTION (abstract methods), ENCAPSULATION (private fields + getters/setters)
 */
public abstract class Character {

    // === ENCAPSULATED FIELDS ===
    private final String name;
    private int hp;
    private final int maxHp;
    private int mana;
    private final int maxMana;
    private int level;
    private int attackPower;
    private int defense;
    private boolean alive;
    private int speed;           // determines turn order (real-time element)
    private int actionPoints;    // used for real-time actions between turns

    protected List<Ability> abilities;
    protected List<StatusEffect> activeEffects;

    public Character(String name, int maxHp, int maxMana, int attackPower, int defense, int speed) {
        this.name        = name;
        this.maxHp       = maxHp;
        this.hp          = maxHp;
        this.maxMana     = maxMana;
        this.mana        = maxMana;
        this.attackPower = attackPower;
        this.defense     = defense;
        this.speed       = speed;
        this.level       = 1;
        this.alive       = true;
        this.actionPoints = 0;
        this.abilities    = new ArrayList<>();
        this.activeEffects = new ArrayList<>();
        initAbilities();
    }

    // === ABSTRACT METHODS (Abstraction) ===
    /** Each subclass defines its own set of abilities. */
    protected abstract void initAbilities();

    /** Unique passive trait for each character class. */
    public abstract String getPassiveName();

    /** Triggered at the start of each round. */
    public abstract void applyPassive(Character target);

    /** Flavor description shown in battle log. */
    public abstract String getClassDescription();

    // === COMBAT METHODS ===

    /**
     * Takes damage after applying defense reduction.
     * Defense reduces damage by up to 50%.
     */
    public void takeDamage(int rawDamage) {
        if (!alive) return;
        int reduction = Math.min(rawDamage / 2, defense);
        int finalDamage = Math.max(1, rawDamage - reduction);
        hp = Math.max(0, hp - finalDamage);
        System.out.printf("  %s takes %d damage (blocked %d) — HP: %d/%d%n",
                name, finalDamage, reduction, hp, maxHp);
        if (hp == 0) die();
    }

    public void heal(int amount) {
        if (!alive) return;
        int before = hp;
        hp = Math.min(maxHp, hp + amount);
        System.out.printf("  %s heals %d HP — HP: %d/%d%n", name, hp - before, hp, maxHp);
    }

    public boolean spendMana(int cost) {
        if (mana < cost) {
            System.out.printf("  %s doesn't have enough mana! (%d/%d)%n", name, mana, cost);
            return false;
        }
        mana -= cost;
        return true;
    }

    public void restoreMana(int amount) {
        mana = Math.min(maxMana, mana + amount);
    }

    public void addEffect(StatusEffect effect) {
        activeEffects.add(effect);
        System.out.printf("  [EFFECT] %s is now %s%n", name, effect.getName());
    }

    /** Ticks all active status effects and removes expired ones. */
    public void tickEffects() {
        List<StatusEffect> expired = new ArrayList<>();
        for (StatusEffect effect : activeEffects) {
            effect.apply(this);
            if (effect.isExpired()) {
                expired.add(effect);
                System.out.printf("  [EFFECT] %s wore off on %s%n", effect.getName(), name);
            }
        }
        activeEffects.removeAll(expired);
    }

    /** Accumulates action points based on speed (real-time element). */
    public void accumulateActionPoints() {
        actionPoints += speed;
    }

    /** Returns true if enough action points for an extra action. */
    public boolean hasExtraAction() {
        return actionPoints >= 100;
    }

    public void consumeActionPoints() {
        actionPoints -= 100;
    }

    public void levelUp() {
        level++;
        int hpGain   = 10 + (int)(maxHp * 0.05);
        int manaGain = 5  + (int)(maxMana * 0.05);
        // can't change maxHp directly since it's final — heal equivalent
        heal(hpGain);
        restoreMana(manaGain);
        attackPower += 2;
        defense     += 1;
        System.out.printf("  *** %s reached level %d! ATK +2, DEF +1 ***%n", name, level);
    }

    private void die() {
        alive = false;
        System.out.printf("  *** %s has been defeated! ***%n", name);
    }

    // === GETTERS (Encapsulation) ===
    public String getName()        { return name; }
    public int    getHp()          { return hp; }
    public int    getMaxHp()       { return maxHp; }
    public int    getMana()        { return mana; }
    public int    getMaxMana()     { return maxMana; }
    public int    getLevel()       { return level; }
    public int    getAttackPower() { return attackPower; }
    public int    getDefense()     { return defense; }
    public int    getSpeed()       { return speed; }
    public boolean isAlive()       { return alive; }
    public List<Ability> getAbilities() { return abilities; }
    public List<StatusEffect> getActiveEffects() { return activeEffects; }

    // === SETTERS with guards ===
    public void setAttackPower(int val) { this.attackPower = Math.max(1, val); }
    public void setDefense(int val)     { this.defense     = Math.max(0, val); }
    public void setSpeed(int val)       { this.speed       = Math.max(1, val); }

    public String getStatusBar() {
        int hpBars   = (int)((double) hp   / maxHp   * 10);
        int manaBars = (int)((double) mana / maxMana * 10);
        String hpBar   = "█".repeat(hpBars)   + "░".repeat(10 - hpBars);
        String manaBar = "█".repeat(manaBars) + "░".repeat(10 - manaBars);
        return String.format("%-12s | HP [%s] %3d/%3d | MP [%s] %3d/%3d | LVL %d | SPD %d",
                name, hpBar, hp, maxHp, manaBar, mana, maxMana, level, speed);
    }
}
