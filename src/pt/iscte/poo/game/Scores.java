
package pt.iscte.poo.game;

public class Scores {

    private String playerName;
    private long time;
    private int moves;

    public Scores(String playerName, long time, int moves) {
        this.playerName = playerName;
        this.time = time;
        this.moves = moves;
    }

    public String getPlayerName() {
        return playerName;
    }

    public long getTime() {
        return time;
    }

    public int getMoves() {
        return moves;
    }
}
