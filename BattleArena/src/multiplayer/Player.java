package multiplayer;

import model.Character;

/**
 * Wraps a Character with session/multiplayer state.
 * Separates game logic (Character) from session logic (Player).
 * Demonstrates: ENCAPSULATION — score, wins, connection state are Player concerns, not Character concerns.
 */
public class Player {

    private final String playerId;
    private final String username;
    private Character character;
    private int wins;
    private int losses;
    private int totalDamageDealt;
    private boolean connected;

    public Player(String playerId, String username) {
        this.playerId   = playerId;
        this.username   = username;
        this.wins       = 0;
        this.losses     = 0;
        this.totalDamageDealt = 0;
        this.connected  = true;
    }

    public void assignCharacter(Character character) {
        this.character = character;
        System.out.printf("  Player [%s] picks %s (%s)%n",
                username, character.getName(), character.getClassDescription());
    }

    public void recordWin()  { wins++;   if (character != null) character.levelUp(); }
    public void recordLoss() { losses++; }

    public void addDamageDealt(int dmg) { totalDamageDealt += dmg; }

    public String getStats() {
        return String.format("Player: %-10s | W:%d L:%d | Total DMG: %d",
                username, wins, losses, totalDamageDealt);
    }

    // Getters
    public String    getPlayerId()   { return playerId; }
    public String    getUsername()   { return username; }
    public Character getCharacter()  { return character; }
    public int       getWins()       { return wins; }
    public int       getLosses()     { return losses; }
    public boolean   isConnected()   { return connected; }
    public void      disconnect()    { connected = false; }
}
