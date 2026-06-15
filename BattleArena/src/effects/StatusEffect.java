package effects;

import model.Character;

/**
 * Abstract StatusEffect — demonstrates ABSTRACTION + POLYMORPHISM.
 * Each concrete effect applies differently when apply() is called.
 */
public abstract class StatusEffect {

    private final String name;
    private int duration;
    private final String emoji;

    public StatusEffect(String name, int duration, String emoji) {
        this.name     = name;
        this.duration = duration;
        this.emoji    = emoji;
    }

    /** Polymorphic: each subclass does something different to the character each tick. */
    public abstract void apply(Character target);

    protected void tick() { duration--; }

    public boolean isExpired() { return duration <= 0; }
    public String getName()    { return emoji + " " + name; }
    public int getDuration()   { return duration; }
}
