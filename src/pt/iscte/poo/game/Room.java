package pt.iscte.poo.game;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

import objects.*;

import pt.iscte.poo.utils.*;

public class Room {

    private final List<GameObject> objects;
    private String roomName;
    private Baba player;

    private int cols;
    private int rows;
    private int moves;
    private boolean dead;

    private final EnumSet<BoxProperty> properties =
        EnumSet.noneOf(BoxProperty.class);

    //cria a sala com a lista de objetos vazia
    public Room() {
        objects = new ArrayList<>();
    }

    //guarda o nome do ficheiro da sala
    private void setName(String name) {
        roomName = name;
    }

    //devolve o nome do ficheiro da sala
    public String getName() {
        return roomName;
    }

    //junta o objeto a sala
    public void addObject(GameObject obj) {
        objects.add(obj);
    }

    //devolve uma copia da lista de objetos
    public List<GameObject> getObjects() {
        return List.copyOf(objects);
    }

    public Baba getPlayer() {
        return player;
    }

    //devolve os movimentos validos desta tentativa
    public int getMoves() {
        return moves;
    }

    //verifica se a casa fica dentro do mapa
    public boolean isInside(Point2D position) {
        int x = position.getX();
        int y = position.getY();

        return x >= 0 && x < cols && y >= 0 && y < rows;
    }

    //devolve tudo o que está nesta casa, incluindo a terra
    public List<GameObject> getObjectsAt(Point2D position) {
        List<GameObject> result = new ArrayList<>();

        for (GameObject object : objects) {
            if (object.getPosition().equals(position)) {
                result.add(object);
            }
        }

        return result;
    }

    //verifica se a casa tem uma parede
    public boolean isWall(Point2D position) {
        for (GameObject object : getObjectsAt(position)) {
            if (object instanceof Wall) {
                return true;
            }
        }

        return false;
    }

    //le as dimensoes, o terreno e os objetos do ficheiro
    //desenha a sala
    //chama logo evaluateRules() para que uma frase já montada tenha efeito na primeira jogada
    public static Room readRoom(File f) {
        Room r = new Room();
        r.setName(f.getName());

        try (Scanner scanner = new Scanner(f)) {
            if (!scanner.hasNextLine()) {
                throw new IllegalArgumentException("Empty room file.");
            }

            String dimensions = scanner.nextLine();
            String[] values = dimensions.split(",", -1);

            if (values.length != 2) {
                throw new IllegalArgumentException(
                    "Expected dimensions: cols,rows"
                );
            }

            r.cols = Integer.parseInt(values[0].trim());
            r.rows = Integer.parseInt(values[1].trim());

            if (r.cols <= 0 || r.rows <= 0) {
                throw new IllegalArgumentException(
                    "Room dimensions must be positive."
                );
            }

            for (int y = 0; y < r.rows; y++) {
                if (!scanner.hasNextLine()) {
                    throw new IllegalArgumentException(
                        "Missing map row: " + y
                    );
                }

                String linha = scanner.nextLine();

                if (linha.length() != r.cols) {
                    throw new IllegalArgumentException(
                        "Invalid map width at row " + y
                    );
                }

                for (int x = 0; x < r.cols; x++) {
                    char element = linha.charAt(x);
                    Point2D position = new Point2D(x, y);

                    r.addObject(new Dirt(position));
                    switch (element) {
                        case 'g': r.addObject(new Grass(position)); break;
                        case 'X': r.addObject(new Wall(position)); break;
                        case 'x': r.addObject(new CrackedWall(position)); break;
                        case 'H': r.addObject(new Hole(position)); break;
                        case ' ': break;
                        default:
                            throw new IllegalArgumentException("Unknown map tile: " + element);
                    }
                }
            }

            while (scanner.hasNextLine()) {
                String linha = scanner.nextLine();

                if (linha.isBlank()) {
                    continue;
                }

                String[] dados = linha.split(",", -1);

                if (dados.length < 3) {
                    throw new IllegalArgumentException(
                        "Invalid object entry: " + linha
                    );
                }

                String nome = dados[0].trim();
                int x = Integer.parseInt(dados[1].trim());
                int y = Integer.parseInt(dados[2].trim());

                Point2D position = new Point2D(x, y);

                if (!r.isInside(position)) {
                    throw new IllegalArgumentException(
                        "Object outside the map: " + linha
                    );
                }

                if (nome.equals("baba")) {
                    if (r.player != null || dados.length > 4) {
                        throw new IllegalArgumentException(
                            "Invalid or duplicate Baba: " + linha
                        );
                    }

                    String direction = "r";

                    if (dados.length == 4 && !dados[3].isBlank()) {
                        direction = dados[3].trim();
                    }

                    if (!direction.matches("[urdl]")) {
                        throw new IllegalArgumentException(
                            "Invalid Baba direction: " + linha
                        );
                    }

                    if (r.isWall(position)) {
                        throw new IllegalArgumentException(
                            "Baba starts inside a wall."
                        );
                    }

                    r.player = new Baba(position, direction);
                    r.addObject(r.player);

                } else if (nome.equals("ghost")) {
                    String direction = dados.length == 4 ? dados[3].trim() : "r";
                    if (dados.length > 4 || !direction.matches("[urdl]")) {
                        throw new IllegalArgumentException("Direcao de fantasma invalida: " + linha);
                    }
                    r.addObject(new Ghost(position, direction));
                } else {
                    if (dados.length != 3) {
                        throw new IllegalArgumentException(
                            "Expected name,x,y: " + linha
                        );
                    }

                    switch (nome) {
                        case "rock":
                            r.addObject(new Rock(position));
                            break;

                        case "box":
                            r.addObject(new Box(position));
                            break;

                        case "flag":
                            r.addObject(new Flag(position));
                            break;

                        case "wordBox":
                            r.addObject(new WordTile(position, WordType.BOX));
                            break;

                        case "wordIs":
                            r.addObject(new WordTile(position, WordType.IS));
                            break;

                        case "wordWin":
                            r.addObject(new WordTile(position, WordType.WIN));
                            break;

                        case "wordMove":
                            r.addObject(new WordTile(position, WordType.MOVE));
                            break;

                        case "wordStop":
                            r.addObject(new WordTile(position, WordType.STOP));
                            break;

                        case "acid":
                            r.addObject(new Acid(position));
                            break;

                        case "bomb":
                            r.addObject(new Bomb(position));
                            break;

                        default:
                            throw new IllegalArgumentException(
                                "Unknown object: " + nome
                            );
                    }
                }
            }

        } catch (FileNotFoundException e) {
            throw new IllegalStateException(
                "Room file not found: " + f.getPath(), e
            );
        }

        if (r.player == null) {
            throw new IllegalArgumentException(
                "Missing Baba in " + f.getName()
            );
        }

        r.resolveContacts();
        r.evaluateRules();
        return r;
    }

    //verifica se a caixa tem esta propriedade (property) ativa
    public boolean hasProperty(BoxProperty property) {
        return properties.contains(property);
    }

    //volta a ler as palavras nas posicoes atuais para saber que regras continuam ativas
    public void evaluateRules() {
        properties.clear();//limpa as propriedades que estiverem ativas

        for (GameObject object : objects) {//
            if (object instanceof WordTile word
                    && word.getType() == WordType.BOX) { //olha apenas a partir das palavras BOX para a direita e para baixo

                evaluateSentence(word.getPosition(), Direction.RIGHT);
                evaluateSentence(word.getPosition(), Direction.DOWN);
            }
        }
    }

    //procura IS e uma propriedade nas duas casas a seguir a BOX
    private void evaluateSentence(Point2D start, Direction direction) {
        Point2D middle = start.plus(direction.asVector());//start é a casa da box a partir daí calcula as casas com vetor direção
        Point2D end = middle.plus(direction.asVector());

        if (!hasWordAt(middle, WordType.IS)) {
            return; //se não tiver is no meio não há frase
        }

        if (hasWordAt(end, WordType.WIN)) {
            properties.add(BoxProperty.WIN);
        }

        if (hasWordAt(end, WordType.MOVE)) {
            properties.add(BoxProperty.MOVE);
        }

        if (hasWordAt(end, WordType.STOP)) {
            properties.add(BoxProperty.STOP);
        }
    }

    //procura uma palavra especifica nesta casa
    private boolean hasWordAt(Point2D position, WordType type) {//procura palavras nesta casa
        for (GameObject object : getObjectsAt(position)) {// chama getObjectsAt para obter os objetos na casa
            if (object instanceof WordTile word//procura wordtiles
                    && word.getType() == type) {//se o tipo da word tile for igual ao que pedi devolve true
                return true;
            }
        }

        return false;
    }

    //verifica se MOVE esta ativo ao mesmo tempo que STOP ou WIN
    // && faz com que ele leia da esquerda para a direita até falhar
    public boolean hasRuleConflict() {
        return hasProperty(BoxProperty.MOVE)&& (hasProperty(BoxProperty.STOP)|| hasProperty(BoxProperty.WIN));
    }

    //tenta mover o Baba e os objetos que estiverem a sua frente
    public boolean tryMove(Direction direction) {
        if (dead) {
            return false;
        }
        Point2D destination = player.getPosition().plus(direction.asVector());

        if (isInside(destination) && !isWall(destination)
                && getObjectsAt(destination).stream().anyMatch(Acid.class::isInstance)) {
            dead = true;
            return false;
        }

        Set<Pushable> plan = new LinkedHashSet<>();
        if (!planEntry(destination, direction, true, false, player, plan)) {
            return false;
        }

        applyPushes(plan, destination, direction, true);
        player.move(direction);
        moves++;
        resolveContacts();
        evaluateRules();
        if (!dead && !hasRuleConflict()) {
            moveGhosts(direction.opposite());
        }
        evaluateRules();
        return true;
    }

    //move cada fantasma uma casa no sentido oposto ao Baba
    private void moveGhosts(Direction direction) {
        for (GameObject object : List.copyOf(objects)) {
            if (!(object instanceof Ghost ghost) || !objects.contains(ghost)) { //se o object não for um ghost não cria a variável ghost com esse tipo
                continue;
            }
            Point2D destination = ghost.getPosition().plus(direction.asVector());
            Set<Pushable> plan = new LinkedHashSet<>(); //cria-se um plano vazio para guardar os objetos que terão de ser empurrados
            if (planEntry(destination, direction, true, false, ghost, plan)) {
                var occupants = getObjectsAt(destination);
                if (occupants.contains(player) || occupants.stream().anyMatch(Flag.class::isInstance)) {
                    dead = true; // se a casa para onde o fantasma vai tiver o player ou a Flag termina o jogo
                }
                applyPushes(plan, destination, direction, false);
                ghost.move(direction);
                resolveContacts();
            }
        }
    }

    //aplica a cadeia validada sem acender bombas empurradas pelo fantasma
    private void applyPushes(Set<Pushable> plan, Point2D destination,
                             Direction direction, boolean pushedByBaba) {
        for (Pushable object : plan) {
            boolean direct = pushedByBaba && object.getPosition().equals(destination);
            object.setPosition(object.getPosition().plus(direction.asVector()));
            object.onPushed(direct);
        }
    }

    //valida toda a cadeia antes de mexer nas posicoes
    private boolean planEntry(Point2D destination, Direction direction, boolean first, //first é true se for o baba ou o ghost, false no resto
                              boolean previousWasWord, GameObject moving, Set<Pushable> plan) {
        boolean ghostEntry = first && moving instanceof Ghost;
        if (!isInside(destination)) {
            return false;
        }

        for (GameObject object : getObjectsAt(destination)) {
            //a pedra desaparece quando se sobrepoe ao acido
            if ((moving instanceof Rock && object instanceof Acid)
                    || (moving instanceof Acid && object instanceof Rock)) {
                continue;
            }
            if (object instanceof Pushable pushable
                    && pushable.canBePushed(this, first && !ghostEntry)) {
                if (previousWasWord && object instanceof WordTile) {
                    return false;
                }
                Point2D next = destination.plus(direction.asVector());
                if (!planEntry(next, direction, false, object instanceof WordTile, object, plan)) {
                    return false;
                }
                plan.add(pushable);
            } else if (!object.canBeTraversed(this, moving)) {
                return false;
            }
        }
        return true;
    }

    //resolve os encontros antes de deixar o fantasma fazer outra jogada
    private void resolveContacts() {
        for (GameObject object : List.copyOf(objects)) {
            if (object instanceof Acid) {
                objects.removeIf(other -> other instanceof Rock
                        && other.getPosition().equals(object.getPosition()));
            }
            if (object instanceof Ghost && (object.getPosition().equals(player.getPosition())
                    || getObjectsAt(object.getPosition()).stream().anyMatch(Flag.class::isInstance))) {
                dead = true;
            }
        }
        resolveHoles();
    }

    //verifica se o Baba morreu nesta tentativa
    public boolean isDead() {
        return dead;
    }

    //conta um tick nas bombas e aplica as explosoes antes de voltar a ler as regras
    public void tick() {
        List<Bomb> expired = new ArrayList<>();
        for (GameObject object : objects) {
            if (object instanceof Bomb bomb && bomb.advanceFuse()) {
                expired.add(bomb);
            }
        }

        if (expired.isEmpty()) {
            return;
        }

        //as bombas que chegam a zero neste tick explodem juntas, mesmo que estejam lado a lado
        objects.removeAll(expired);
        Set<Point2D> blast = new LinkedHashSet<>();
        for (Bomb bomb : expired) {
            blast.add(bomb.getPosition());
            blast.addAll(bomb.getPosition().getWideNeighbourhoodPoints());
        }

        List<CrackedWall> crackedWalls = new ArrayList<>();
        for (GameObject object : List.copyOf(objects)) {
            if (!blast.contains(object.getPosition())
                    || object instanceof Dirt || object instanceof Hole) {
                continue;
            }
            if (object == player) {
                dead = true;
            } else {
                objects.remove(object);
                if (object instanceof Wall) {
                    crackedWalls.add(new CrackedWall(object.getPosition()));
                }
            }
        }
        objects.addAll(crackedWalls);
        resolveContacts();
        evaluateRules();
    }

    //verifica se existe um buraco na posicao da caixa
    public boolean hasHoleAt(Point2D position) {
        return getObjectsAt(position).stream().anyMatch(Hole.class::isInstance);
    }

    //retira os objetos que cairam num buraco e mantem a terra
    private void resolveHoles() {
        for (GameObject object : List.copyOf(objects)) {
            if (!(object instanceof Hole)) {
                continue;
            }
            List<GameObject> occupants = getObjectsAt(object.getPosition());
            if (occupants.stream().anyMatch(Box.class::isInstance)) {
                continue;
            }
            if (occupants.contains(player)) {
                dead = true;
            }
            for (GameObject occupant : occupants) {
                if (occupant instanceof PhysicalObject || occupant instanceof WordTile || occupant instanceof Ghost) {
                    objects.remove(occupant);
                }
            }
        }
    }

    //verifica se o Baba chegou a bandeira ou a uma caixa com WIN
    public boolean isWon() {
        if (dead || hasRuleConflict()) {
            return false;
        }
        for (GameObject object : getObjectsAt(player.getPosition())) {
            if (object instanceof Flag) {
                return true;
            }

            if (object instanceof Box && hasProperty(BoxProperty.WIN)) {
                return true;
            }
        }

        return false;
    }
}
