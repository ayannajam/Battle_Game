package util;

import model.Archer;
import model.Mage;
import model.Warrior;

/**
 * Factory for creating characters by type string.
 * Keeps object creation centralized — easy to add new classes later.
 */
public class CharacterFactory {

    public static model.Character create(String type, String name) {
        return switch (type.toLowerCase()) {
            case "warrior" -> new Warrior(name);
            case "mage"    -> new Mage(name);
            case "archer"  -> new Archer(name);
            default        -> throw new IllegalArgumentException("Unknown class: " + type);
        };
    }

    public static void printRoster() {
        System.out.println("\n  Available classes:");
        System.out.println("  [1] Warrior — " + new Warrior("?").getClassDescription());
        System.out.println("  [2] Mage    — " + new Mage("?").getClassDescription());
        System.out.println("  [3] Archer  — " + new Archer("?").getClassDescription());
    }
}
