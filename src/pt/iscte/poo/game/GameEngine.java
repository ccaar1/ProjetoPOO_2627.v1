package pt.iscte.poo.game;

import java.awt.event.KeyEvent;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import objects.Baba;
import objects.GameObject;
import objects.Tickable;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.observer.*;
import pt.iscte.poo.utils.Direction;

public class GameEngine implements Observer {

    private static GameEngine INSTANCE = new GameEngine();
    private static final String ROOMS_DIRECTORY = "rooms";

    private Room currentRoom;
    private int lastTickProcessed = 0;

    private int currentRoomIndex = 0;

    private int levelMoves = 0;
    private int totalMoves = 0;

    private HighScores highScores = new HighScores();
    private boolean gameFinished = false;

    private final long startTime = System.currentTimeMillis();

    private GameEngine() {
        if (!loadRoom(0)) {
            throw new IllegalStateException("Could not load room0.txt");
        }
        updateGUI(); //atualizar GUI e importante
    }

    //retorna o tempo decorrido desde o inicio do jogo em segundos
    private long getElapsedSeconds() {
        return (System.currentTimeMillis() - startTime) / 1000;
    }

    //converte o tempo para minutos e segundos
    private String getFormattedTime() {
        long seconds = getElapsedSeconds();

        long minutes = seconds / 60;
        long remainingSeconds = seconds % 60;

        return String.format("%02d:%02d", minutes, remainingSeconds);
    }

    public static GameEngine getInstance() {
        return INSTANCE;
    }

    //carrega uma sala e trata os erros de leitura sem substituir a sala atual caso ocorra um erro
    private boolean loadRoom(int index) {
        File roomFile = new File(ROOMS_DIRECTORY + "/room" + index + ".txt");

        try {
            Room room = Room.readRoom(roomFile);
            currentRoom = room;
            currentRoomIndex = index;
            levelMoves = 0;
            // Evita processar ticks antigos no nivel acabado de carregar
            lastTickProcessed = ImageGUI.getInstance().getTicks();
            return true;
        } catch (FileNotFoundException e) {
            showRoomError(roomFile, e);
        } catch (InvalidRoomException e) {
            showRoomError(roomFile, e);
        }
        return false;
    }

    //interrompe o jogo quando nao e possivel carregar uma sala
    private void showRoomError(File roomFile, Exception e) {
        gameFinished = true;
        System.err.println("Error loading " + roomFile.getPath() + ": " + e.getMessage());
        ImageGUI.getInstance().showMessage("Room error", roomFile.getPath() + "\n" + e.getMessage());
    }

    //reinicia o nivel atual
    private void restartRoom() {
        if (loadRoom(currentRoomIndex)) {
            updateGUI();
        }
    }

    @Override
    public void update(Observed source) { //le as teclas e processa os ticks

        if (gameFinished) {
            return;
        }
        if (checkRoomState()) {
            ImageGUI.getInstance().update();
            return;
        }
        if (ImageGUI.getInstance().wasKeyPressed()) {
            int k = ImageGUI.getInstance().keyPressed();
            if (k == KeyEvent.VK_R) {
                restartRoom();
                ImageGUI.getInstance().update();
                return;
            }

            if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_UP || k == KeyEvent.VK_DOWN) {
                Direction d = Direction.directionFor(k);

                //a Room trata os empurroes, interacoes, regras e movimentos dos fantasmas
                boolean moved = currentRoom.movePlayer(d);
                if (moved) {
                    levelMoves++;
                    totalMoves++;
                }
                //verifica o estado da sala mesmo quando movePlayer retorna false
                if (checkRoomState()) {
                    ImageGUI.getInstance().update();
                    return;
                }
                updateGUI();
            }
        }
        int t = ImageGUI.getInstance().getTicks();
        while (lastTickProcessed < t) {
            processTick();

            //os ticks tambem podem destruir palavras, matar o jogador ou alterar o objetivo
            if (checkRoomState()) {
                break;
            }
        }
        ImageGUI.getInstance().update();
    }

    //verifica se o nivel deve ser reiniciado ou se o jogador passou de nivel
    private boolean checkRoomState() {
        if (currentRoom.hasInvalidRules() || currentRoom.isPlayerDead()) {
            restartRoom();
            return true;
        }
        if (currentRoom.isLevelWon()) {
            loadNextRoom();
            return true;
        }
        return false;
    }

    //processa um tick em todos os objetos que implementam Tickable
    private void processTick() {
        lastTickProcessed++;
        List<GameObject> snapshot =
            new ArrayList<>(currentRoom.getObjects());

        for (GameObject obj : snapshot) {
            //uma explosao pode remover objetos antes de chegar a vez de processar o seu tick
            if (currentRoom.getObjects().contains(obj) && obj instanceof Tickable) {
                ((Tickable) obj).onTick(currentRoom);
            }
            //nao continua a processar objetos se o nivel ja terminou
            if (currentRoom.isPlayerDead() || currentRoom.hasInvalidRules() || currentRoom.isLevelWon()) {
                break;
            }
        }

        currentRoom.updateRules(); //os ticks podem alterar a posicao ou destruir palavras
        updateGUI();
    }

    //carrega o nivel seguinte caso exista
    private void loadNextRoom() {

        int nextRoomIndex = currentRoomIndex + 1;

        File nextRoomFile = new File(
            ROOMS_DIRECTORY + "/room" + nextRoomIndex + ".txt"
        );

        // verifica se existe um nivel seguinte
        if (!nextRoomFile.exists()) {
            finishGame();
            return;
        }

        // atualiza o nivel atual
        if (loadRoom(nextRoomIndex)) {
            updateGUI();
        }
    }

    //atualiza as imagens e a barra informativa do jogo
    public void updateGUI() {
        if (currentRoom != null) {
            ImageGUI.getInstance().clearImages();
            ImageGUI.getInstance().addImages(currentRoom.getObjects());

            ImageGUI.getInstance().setStatusMessage(" Room " + currentRoomIndex + " | Movements: " + levelMoves + " | Total: " + totalMoves + " | Time: " + getFormattedTime() + " | R para reiniciar");
        }
    }

    //retorna a personagem controlada pelo jogador
    public Baba getPlayer() {
        return currentRoom.getPlayer();
    }

    //termina o jogo e guarda a pontuacao do jogador
    private void finishGame() {
        if (gameFinished) {
            return;
        }

        gameFinished = true;
        long finalTime = getElapsedSeconds(); //guarda o tempo antes de pedir o nome do jogador

        ImageGUI gui = ImageGUI.getInstance();

        gui.showMessage(
            "Congrats!",
            "You completed the game!\n" +
            "Time: " + String.format("%02d:%02d", finalTime / 60, finalTime % 60) + "\n" +
            "Total movements: " + totalMoves
        );

        String playerName = gui.showInputDialog(
            "Highscores",
            "Enter your name:"
        );

        if (playerName != null && !playerName.trim().isEmpty()) {
            highScores.addScore(
                playerName.trim(),
                finalTime,
                totalMoves
            );
        }

        showHighScores();
    }

    //apresenta as dez melhores pontuacoes
    private void showHighScores() {
        StringBuilder message = new StringBuilder();

        message.append("TOP 10 HIGHSCORES\n\n");

        List<Scores> scores = highScores.getScores();

        if (scores.isEmpty()) {
            message.append("No scores yet.");
        } else {
            int position = 1;

            for (Scores score : scores) {
                long minutes = score.getTime() / 60;
                long seconds = score.getTime() % 60;

                message.append(position)
                    .append(". ")
                    .append(score.getPlayerName())
                    .append(" | ")
                    .append(String.format("%02d:%02d", minutes, seconds))
                    .append(" | ")
                    .append(score.getMoves())
                    .append(" moves\n");

                position++;
            }
        }

        ImageGUI.getInstance().showMessage(
            "Highscores",
            message.toString()
        );
    }
}
