package pt.iscte.poo.game;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import pt.iscte.poo.utils.Direction;

//guarda o nivel atual, o tempo e os movimentos da partida
final class GameSession {

    private final Path roomsDirectory;
    private final long startedAt;
    private Room room;
    private int level;
    private int totalMoves;
    private long finishedTimeMillis;
    private boolean finished;

    //carrega o nivel zero e comeca a contar o tempo
    GameSession(Path roomsDirectory) {
        this.roomsDirectory = roomsDirectory;
        reload();
        startedAt = System.nanoTime();
    }

    //devolve a sala em que estamos a jogar
    Room room() {
        return room;
    }

    //tenta mover o Baba e soma os movimentos validos ao total
    void move(Direction direction) {
        if (!finished) {
            if (room.tryMove(direction)) {
                totalMoves++;
            }
            resolveOutcome();
        }
    }

    //avanca um tick no nivel atual
    void tick() {
        if (!finished) {
            room.tick();
            resolveOutcome();
        }
    }

    //reinicia o nivel e volta a zero nos movimentos desta tentativa
    void restart() {
        if (!finished) {
            reload();
        }
    }

    //verifica se ja terminamos o ultimo nivel
    boolean isFinished() {
        return finished;
    }

    //devolve o tempo e o total de movimentos para a classificacao
    HighScores.Score score() {
        return new HighScores.Score(elapsedMillis(), totalMoves);
    }

    //prepara o texto da barra por cima do mapa
    String status() {
        return "Nivel " + level + " | Movimentos: " + room.getMoves()
                + " | Total: " + totalMoves + " | Tempo: " + elapsedMillis() / 1000
                + " s" + (finished ? " | Fim de jogo" : " | R: reiniciar");
    }

    //calcula o tempo decorrido e conserva o tempo final quando ganhamos
    private long elapsedMillis() {
        return finished ? finishedTimeMillis
                : TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
    }

    //trata a morte e os conflitos antes de verificar a passagem de nivel
    private void resolveOutcome() {
        if (room.isDead() || room.hasRuleConflict()) {
            reload();
        } else if (room.isWon()) {
            Path nextRoom = roomPath(level + 1);
            if (Files.notExists(nextRoom)) {
                finishedTimeMillis = elapsedMillis();
                finished = true;
            } else {
                room = Room.readRoom(nextRoom.toFile());
                level++;
            }
        }
    }

    //volta a ler o mapa para repor as posicoes iniciais
    private void reload() {
        room = Room.readRoom(roomPath(level).toFile());
    }

    //obtem o caminho do ficheiro a partir do numero do nivel
    private Path roomPath(int number) {
        return roomsDirectory.resolve("room" + number + ".txt");
    }
}
