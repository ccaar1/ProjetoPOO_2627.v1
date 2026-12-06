package pt.iscte.poo.game;

import java.awt.event.KeyEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import objects.Baba;
import objects.GameObject;
import objects.Tickable;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.observer.Observed;
import pt.iscte.poo.observer.Observer;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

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
        currentRoom = Room.readRoom(new File(ROOMS_DIRECTORY + "/room0.txt"));
        updateGUI(); //atualizar GUI e importante
    }
    private long getElapsedSeconds() {
    return (System.currentTimeMillis() - startTime) / 1000;
}

    private String getFormattedTime() {
        long seconds = getElapsedSeconds();

        long minutes = seconds / 60;
        long remainingSeconds = seconds % 60;

        return String.format("%02d:%02d", minutes, remainingSeconds);
    }

	public static GameEngine getInstance() {
		return INSTANCE;
	}
    private void restartRoom() {
        
        File roomFile = new File(ROOMS_DIRECTORY + "/room" + currentRoomIndex + ".txt");

        currentRoom = Room.readRoom(roomFile);
        levelMoves = 0;
        // Evita processar ticks antigos no nivel acabado de carregar
        lastTickProcessed = ImageGUI.getInstance().getTicks();

        updateGUI();

        
    }

    @Override
    public void update(Observed source) { //le as teclas e processa os ticks

        if (currentRoom.isPlayerDead()) {
            restartRoom();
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
                

                boolean moved = currentRoom.movePlayer(d);
                if (moved) {
                    levelMoves++;
                    totalMoves++;
                }
                if (currentRoom.hasInvalidRules()) {
                    restartRoom();
                } else if (currentRoom.isPlayerDead()) {
                    restartRoom();
                } else if (currentRoom.isLevelWon()) {
                    loadNextRoom();
                } else {
                    updateGUI();
                }
            }
        }
        int t = ImageGUI.getInstance().getTicks();
        while (lastTickProcessed < t) {
            processTick();

            if (currentRoom.isPlayerDead()) {
                restartRoom();
                break;
            }
        }
        ImageGUI.getInstance().update();

        if (gameFinished) {
            return;
        }
    }

    
    
    private void processTick() {
        lastTickProcessed++;
        List<GameObject> snapshot =
        new ArrayList<>(currentRoom.getObjects());

        for (GameObject obj : snapshot) {
            if (obj instanceof Tickable) {
                ((Tickable) obj).onTick(currentRoom);
            }
        }

        updateGUI();
    }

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
        currentRoomIndex = nextRoomIndex;
        currentRoom = Room.readRoom(nextRoomFile);
        levelMoves = 0;
        
        updateGUI();

        
    }
    public void updateGUI() {
        if (currentRoom != null) {
            ImageGUI.getInstance().clearImages();
            ImageGUI.getInstance().addImages(currentRoom.getObjects());

            ImageGUI.getInstance().setStatusMessage(" Room " + currentRoomIndex + " | Movements: " + levelMoves + " | Total: " + totalMoves + " | Time: " + getFormattedTime() + " | R para reiniciar");
        }
    }


    public Baba getPlayer() {
        return currentRoom.getPlayer();
    }

    private void finishGame() {
        if (gameFinished) {
            return;
        }

        gameFinished = true;

        ImageGUI gui = ImageGUI.getInstance();

        gui.showMessage(
            "Congrats!",
            "You completed the game!\n" +
            "Time: " + getFormattedTime() + "\n" +
            "Total movements: " + totalMoves
        );

        String playerName = gui.showInputDialog(
            "Highscores",
            "Enter your name:"
        );

        if (playerName != null && !playerName.trim().isEmpty()) {
            highScores.addScore(
                playerName.trim(),
                getElapsedSeconds(),
                totalMoves
            );
        }

        showHighScores();
    }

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
