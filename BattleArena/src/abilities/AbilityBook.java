package abilities;

import model.Character;
import effects.*;

/**
 * All concrete ability subclasses.
 * Demonstrates: POLYMORPHISM — same activate() call, wildly different behavior per class.
 */
public class AbilityBook {

    // ── WARRIOR ABILITIES ─────────────────────────────────────────────────────

    public static class HeavyStrike extends Ability {
        public HeavyStrike() {
            super("Heavy Strike", 10, "150% ATK dmg, chance to stun", TargetType.ENEMY, 1);
        }
        @Override
        public String activate(Character user, Character target) {
            int dmg = (int)(user.getAttackPower() * 1.5);
            target.takeDamage(dmg);
            if (Math.random() < 0.30) {
                target.addEffect(new StunEffect(1));
                return user.getName() + " lands a HEAVY STRIKE on " + target.getName() + " — stunned!";
            }
            return user.getName() + " delivers a HEAVY STRIKE to " + target.getName() + "!";
        }
    }

    public static class ShieldBash extends Ability {
        public ShieldBash() {
            super("Shield Bash", 8, "Dmg + reduces target DEF by 3", TargetType.ENEMY, 2);
        }
        @Override
        public String activate(Character user, Character target) {
            int dmg = user.getAttackPower();
            target.takeDamage(dmg);
            target.setDefense(target.getDefense() - 3);
            return user.getName() + " bashes " + target.getName() + "'s shield — DEF reduced!";
        }
    }

    public static class BattleCry extends Ability {
        public BattleCry() {
            super("Battle Cry", 15, "Boost own ATK +5 for 2 turns", TargetType.SELF, 3);
        }
        @Override
        public String activate(Character user, Character target) {
            user.addEffect(new AttackBoostEffect(5, 2));
            return user.getName() + " lets out a BATTLE CRY — power surging!";
        }
    }

    // ── MAGE ABILITIES ────────────────────────────────────────────────────────

    public static class Fireball extends Ability {
        public Fireball() {
            super("Fireball", 20, "200% ATK + Burn 3 turns", TargetType.ENEMY, 2);
        }
        @Override
        public String activate(Character user, Character target) {
            int dmg = user.getAttackPower() * 2;
            target.takeDamage(dmg);
            target.addEffect(new BurnEffect(3, user.getAttackPower() / 4));
            return user.getName() + " hurls a FIREBALL at " + target.getName() + " — burning!";
        }
    }

    public static class FrostBolt extends Ability {
        public FrostBolt() {
            super("Frost Bolt", 15, "160% ATK + Slow (SPD -3)", TargetType.ENEMY, 1);
        }
        @Override
        public String activate(Character user, Character target) {
            int dmg = (int)(user.getAttackPower() * 1.6);
            target.takeDamage(dmg);
            target.setSpeed(target.getSpeed() - 3);
            return user.getName() + " fires a FROST BOLT — " + target.getName() + " is slowed!";
        }
    }

    public static class Arcane extends Ability {
        public Arcane() {
            super("Arcane Surge", 25, "250% ATK, ignores defense", TargetType.ENEMY, 3);
        }
        @Override
        public String activate(Character user, Character target) {
            // Arcane damage bypasses defense (direct HP reduction through takeDamage trick)
            int dmg = (int)(user.getAttackPower() * 2.5);
            // Temporarily boost defense to 0 — simulate pierce
            int savedDef = target.getDefense();
            target.setDefense(0);
            target.takeDamage(dmg);
            target.setDefense(savedDef);
            return user.getName() + " channels ARCANE SURGE — pure magic bypasses armor!";
        }
    }

    // ── ARCHER ABILITIES ──────────────────────────────────────────────────────

    public static class PiercingShot extends Ability {
        public PiercingShot() {
            super("Piercing Shot", 12, "180% ATK, ignores 50% DEF", TargetType.ENEMY, 1);
        }
        @Override
        public String activate(Character user, Character target) {
            int savedDef = target.getDefense();
            target.setDefense(savedDef / 2);
            int dmg = (int)(user.getAttackPower() * 1.8);
            target.takeDamage(dmg);
            target.setDefense(savedDef);
            return user.getName() + " fires a PIERCING SHOT through " + target.getName() + "'s guard!";
        }
    }

    public static class PoisonArrow extends Ability {
        public PoisonArrow() {
            super("Poison Arrow", 14, "Dmg + Poison 4 turns", TargetType.ENEMY, 2);
        }
        @Override
        public String activate(Character user, Character target) {
            target.takeDamage(user.getAttackPower());
            target.addEffect(new PoisonEffect(4, 5));
            return user.getName() + " fires a POISON ARROW — " + target.getName() + " is poisoned!";
        }
    }

    public static class Evade extends Ability {
        public Evade() {
            super("Evade", 10, "Dodge boost + SPD +4 for 2 turns", TargetType.SELF, 3);
        }
        @Override
        public String activate(Character user, Character target) {
            user.setSpeed(user.getSpeed() + 4);
            return user.getName() + " enters an EVASIVE STANCE — speed surges!";
        }
    }
}
