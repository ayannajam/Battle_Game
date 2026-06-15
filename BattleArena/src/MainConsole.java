/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author DELL
 */
import engine.BattleEngine;
import model.Character;
import multiplayer.Player;
import util.CharacterFactory;
import java.util.Scanner;

public class MainConsole {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║    ⚔  MULTIPLAYER BATTLE ARENA  ⚔     ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println("\n  Game Mode:");
        System.out.println("    [1] Player vs AI");
        System.out.println("    [2] Player vs Player");
        System.out.print("  > ");
        int mode = Integer.parseInt(scanner.nextLine().trim());
        boolean aiMode = (mode == 1);
        System.out.print("\n  Player 1 name: ");
        String name1 = scanner.nextLine().trim();
        Player p1 = new Player("P1", name1);
        CharacterFactory.printRoster();
        System.out.print("  Pick class (1-3): ");
        int cls1 = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("  Character name: ");
        String charName1 = scanner.nextLine().trim();
        p1.assignCharacter(CharacterFactory.create(classFromInt(cls1), charName1));
        Player p2;
        if (aiMode) {
            p2 = new Player("AI", "CPU");
            String[] classes = {"warrior", "mage", "archer"};
            String aiClass = classes[(int)(Math.random() * 3)];
            p2.assignCharacter(CharacterFactory.create(aiClass, "Shadow_" + aiClass));
            System.out.printf("\n  CPU picks: %s\n", p2.getCharacter().getName());
        } else {
            System.out.print("\n  Player 2 name: ");
            String name2 = scanner.nextLine().trim();
            p2 = new Player("P2", name2);
            CharacterFactory.printRoster();
            System.out.print("  Pick class (1-3): ");
            int cls2 = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("  Character name: ");
            String charName2 = scanner.nextLine().trim();
            p2.assignCharacter(CharacterFactory.create(classFromInt(cls2), charName2));
        }
        boolean playAgain = true;
        while (playAgain) {
            BattleEngine engine = new BattleEngine(p1, p2, aiMode);
            engine.run();
            System.out.println("\n  Play again with same characters? [y/n]");
            System.out.print("  > ");
            playAgain = scanner.nextLine().trim().equalsIgnoreCase("y");
            if (playAgain) {
                resetForRematch(p1.getCharacter());
                resetForRematch(p2.getCharacter());
            }
        }
        System.out.println("\n  Final standings:");
        System.out.println("  " + p1.getStats());
        System.out.println("  " + p2.getStats());
        System.out.println("\n  Thanks for playing! ⚔");
    }
    private static void resetForRematch(Character c) {
        c.heal(c.getMaxHp());
        c.restoreMana(c.getMaxMana());
        c.getActiveEffects().clear();
    }
    private static String classFromInt(int n) {
        return switch (n) {
            case 1  -> "warrior";
            case 2  -> "mage";
            case 3  -> "archer";
            default -> "warrior";
        };
    }
}