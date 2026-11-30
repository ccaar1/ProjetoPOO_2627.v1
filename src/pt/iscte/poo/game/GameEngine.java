package pt.iscte.poo.game;

import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import javax.swing.SwingUtilities;

import objects.Baba;
import objects.GameObject;
import pt.iscte.poo.gui.ImageGUI;
import pt.iscte.poo.observer.Observed;
import pt.iscte.poo.observer.Observer;
import pt.iscte.poo.utils.Direction;

public final class GameEngine implements Observer {

    private static final GameEngine INSTANCE = new GameEngine();

    private final ImageGUI gui = ImageGUI.getInstance();
    private final GameSession session = new GameSession(Path.of("rooms"));
    private final Set<GameObject> displayed = new LinkedHashSet<>();
    private int observedTick;

    //inicia a partida e mostra o primeiro mapa
    private GameEngine() {
        refresh();
    }

    //devolve a instancia do motor usada pela GUI
    public static GameEngine getInstance() {
        return INSTANCE;
    }

    //recebe a tecla ou o tick e deixa o Swing atualizar o jogo por ordem
    @Override
    public void update(Observed source) {
        int tick = gui.getTicks();
        int elapsedTicks = tick - observedTick;
        observedTick = tick;
        int key = elapsedTicks == 0 && gui.wasKeyPressed()
                ? gui.keyPressed() : KeyEvent.VK_UNDEFINED;
        if (elapsedTicks > 0 || key != KeyEvent.VK_UNDEFINED) {
            SwingUtilities.invokeLater(() -> updateSession(elapsedTicks, key));
        }
    }

    //regista o motor como observador e guarda o tick inicial
    void start() {
        synchronized (gui) {
            observedTick = gui.getTicks();
            gui.registerObserver(this);
        }
    }

    //trata os ticks e a tecla recebida e verifica se a partida acabou
    private void updateSession(int elapsedTicks, int key) {
        if (session.isFinished()) {
            return;
        }
        for (int i = 0; i < elapsedTicks; i++) {
            session.tick();
        }
        if (key == KeyEvent.VK_R) {
            session.restart();
        } else if (Direction.isDirection(key)) {
            session.move(Direction.directionFor(key));
        }
        refresh();
        if (session.isFinished()) {
            showResults();
        }
    }

    //retira as imagens que desapareceram, junta as novas e atualiza a janela
    private void refresh() {
        Set<GameObject> current = new LinkedHashSet<>(session.room().getObjects());
        for (GameObject object : displayed) {
            if (!current.contains(object)) {
                gui.removeImage(object);
            }
        }
        for (GameObject object : current) {
            if (!displayed.contains(object)) {
                gui.addImage(object);
            }
        }
        displayed.clear();
        displayed.addAll(current);
        gui.setStatusMessage(session.status());
        gui.update();
    }

    //guarda o resultado e mostra a classificacao
    private void showResults() {
        HighScores.Score score = session.score();
        String ranking;
        try {
            ranking = HighScores.format(HighScores.record(Path.of("highscores.csv"), score));
        } catch (IOException e) {
            System.err.println("Could not save scores: " + e.getMessage());
            ranking = HighScores.format(List.of(score))
                    .replace("</html>", "<p>Erro ao guardar a tabela de resultados.</p></html>");
        }
        gui.showMessage("Fim de jogo - Melhores resultados", ranking);
    }

    //devolve o Baba que a camara vai seguir
    public Baba getPlayer() {
        return session.room().getPlayer();
    }
}
