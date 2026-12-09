
package pt.iscte.poo.game;

public class Scores {

    private String playerName;
    private long time;
    private int moves;

    //construtor da classe Scores
    public Scores(String playerName, long time, int moves) {
        this.playerName = playerName;
        this.time = time;
        this.moves = moves;
    }

    //devolve o nome do jogador
    public String getPlayerName() {
        return playerName;
    }

    //devolve o tempo que o jogador demorou a completar a sala em segundos
    public long getTime() {
        return time;
    }

    //devolve o número de movimentos que o jogador fez para completar a sala
    public int getMoves() {
        return moves;
    }
}
