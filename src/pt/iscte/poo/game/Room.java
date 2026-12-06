package pt.iscte.poo.game;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

import objects.GameObject;
import objects.Baba;
import objects.CrackedWall;
import objects.Dirt;
import objects.Wall;
import objects.Blockable;
import objects.Box;
import objects.Bomb;
import objects.Flag;
import objects.Grass;
import objects.Hole;
import objects.Rock;
import objects.Transposable;
import objects.Interactable;
import objects.Pushable;
import objects.PhysicalObject;
import objects.Terrain;
import objects.Movable;
import objects.Acid;
import objects.Ghost;

import objects.Word;
import objects.WordBox;
import objects.WordIs;
import objects.WordMove;
import objects.WordProperty;
import objects.WordStop;
import objects.WordWin;
import objects.BoxProperty;


import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;


public class Room {

    private List<GameObject> objects;
    private String roomName;
    private Baba player;
    private int cols;
    private int rows;

    private boolean playerDead = false;
    private boolean levelWon = false;

    private Set<BoxProperty> properties = EnumSet.noneOf(BoxProperty.class);

    private boolean invalidRules = false;

    public Room() {
        objects = new ArrayList<>();
    }

    private void setName(String name) {
        roomName = name;
    }

    public String getName() {
        return roomName;
    }

    public void addObject(GameObject obj) {
        objects.add(obj);
    }

    public List<GameObject> getObjects() {
        return objects;
    }

    public static Room readRoom(File f) { //o starter body cria uma sala mas queremos que leia o ficheiro e crie a sala com base no que está no ficheiro
        Room r = new Room();
        r.setName(f.getName());

        try (Scanner scanner = new Scanner(f)) {

            String dimensions = scanner.nextLine(); //dimensoes do nivel
            String[] values = dimensions.split(","); //separa as dimensoes em colunas e linhas

            r.cols = Integer.parseInt(values[0]); //primeiro valor de (a, b) string para int 
            r.rows = Integer.parseInt(values[1]); //segundo valor de (a, b) string para int

        
            for (int y = 0; y < r.rows; y++) { //percorre as n linhas declaradas nas dimensoesdo ficheiro, transformando cada caracter em um objeto correspondente na sala
                String linha = scanner.nextLine();

                for (int x = 0; x < r.cols; x++) { //percorre as colunas da linha
                    char element = linha.charAt(x);
                    Point2D position = new Point2D(x, y);

                    r.addObject(new Dirt(position));

                    
                    switch (element) {
                        case 'X':
                            r.addObject(new Wall(position));
                            break;
                        case 'x':
                            r.addObject(new CrackedWall(position));
                            break;
                        case 'H':
                            r.addObject(new Hole(position));
                            break;
                        case 'g':
                            r.addObject(new Grass(position));
                            break;
                        default:
                            break;
                    }
                }
            } 

            //depois de ler o mapa, le o resto do ficheiro onde sao dadas coordernadas de objetos. 
            //aqui tbm lemos os restantes objetos ainda nao implementados. bomb, flag etc
            while (scanner.hasNextLine()) {
                String linha = scanner.nextLine();

                if (linha.isBlank()) {
                    continue;
                }

                String[] dados = linha.split(",");

                String nome = dados[0];
                int x = Integer.parseInt(dados[1]);
                int y = Integer.parseInt(dados[2]);

                Point2D position = new Point2D(x, y);


                if (nome.equals("baba")) {
                    Baba baba = new Baba(position);
                    r.addObject(baba);
                    r.player = baba;
                }
                switch(nome){
                    
                    case "box":
                        r.addObject(new Box(position));
                        break;
                    case "bomb":
                        r.addObject(new Bomb(position));
                        break;
                    case "flag":
                        r.addObject(new Flag(position));
                        break;
                    case "rock":
                        r.addObject(new Rock(position));
                        break;
                    case "wordBox":
                        r.addObject(new WordBox(position));
                        break;
                    case "wordIs":
                        r.addObject(new WordIs(position));
                        break;
                    case "wordMove":
                        r.addObject(new WordMove(position));
                        break;
                    case "wordStop":
                        r.addObject(new WordStop(position));
                        break;
                    case "wordWin":
                        r.addObject(new WordWin(position));
                        break;
                    case "acid":
                        r.addObject(new Acid(position));
                        break;
                    case "ghost":
                        r.addObject(new Ghost(position));
                        break;
                }
                //usamos o mesmo padrao para os restantes objetos
            }

        } catch (FileNotFoundException e) {
        System.err.println("Room file not found: " + f.getPath());
        }
        r.updateRules();
        return r;
    }

    public boolean isInside(Point2D position) {
        return position.getX() >= 0 && position.getX() < cols && position.getY() >= 0 && position.getY() < rows;
    }
    
    public boolean isBlocked(Point2D position) { //preferencialmente teriamos uma interface bloackable e classes abstratas
        for(GameObject obj : objects){
            if (obj instanceof Blockable && obj.getPosition().equals(position) && ((Blockable) obj).blocksEntry(this)) {
                return true;
            }
            
        }
        return false;

    }

    
    public boolean hasProperty(BoxProperty property) {
        return properties.contains(property);
    }


    public boolean hasWordAt(Point2D position) {
        for (GameObject obj : objects) {
            if (obj instanceof Word && obj.getPosition().equals(position)) {
                return true;
            }
        }

        return false;
    }

    public void updateRules() {

        properties.clear();

        for (GameObject obj : objects) {

            if (!(obj instanceof WordIs)) {
                continue;
            }

            Point2D isPosition = obj.getPosition();

            // Frase horizontal: BOX IS MOVE
            checkSentence(
                new Point2D(isPosition.getX() - 1, isPosition.getY()),
                new Point2D(isPosition.getX() + 1, isPosition.getY())
            );

            // Frase vertical
            checkSentence(
                new Point2D(isPosition.getX(), isPosition.getY() - 1),
                new Point2D(isPosition.getX(), isPosition.getY() + 1)
            );
        }

        invalidRules =
            (properties.contains(BoxProperty.STOP) &&
            properties.contains(BoxProperty.MOVE)) ||
            (properties.contains(BoxProperty.MOVE) &&
            properties.contains(BoxProperty.WIN));
    }

    private void checkSentence(Point2D before, Point2D after) {

        boolean hasBox = false;

        for (GameObject obj : objects) {

            if (obj instanceof WordBox && obj.getPosition().equals(before)) {
                hasBox = true;
            }
        }

        if (!hasBox) {
            return;
        }

        for (GameObject obj : objects) {

            if (obj instanceof WordProperty && obj.getPosition().equals(after)) {

                properties.add(((WordProperty) obj).getProperty());
            }
        }
    }


    public boolean hasInvalidRules() {
        return invalidRules;
    }
    public Baba getPlayer() {
        return player;
    }


    public void removeObject(GameObject obj) {
        objects.remove(obj);
    }

    public void killPlayer() {
        playerDead = true;
    }

    public boolean isPlayerDead() {
        return playerDead;
    }

    public void setLevelWon() {
        levelWon = true;
    }

    public boolean isLevelWon() {
        return levelWon;
    }


    public void processInteractions() {
        List<GameObject> snapshot = new ArrayList<>(objects);

        for (GameObject obj : snapshot) {

            if (!(obj instanceof Interactable)) {
                continue;
            }

            for (GameObject visitor : snapshot) {

                if (obj == visitor) {
                    continue;
                }

                if (!objects.contains(obj) || !objects.contains(visitor)) {
                    continue;
                }

                if (obj.getPosition().equals(visitor.getPosition())) {
                    ((Interactable) obj).interact(visitor, this);
                }
            }
        }
    }

    public void explode(Bomb bomb) {

        Point2D center = bomb.getPosition();

        // percorre as oito posicoes adjacentes
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {

                // Ignora a posicao central da bomba
                if (dx == 0 && dy == 0) {
                    continue;
                }

                Point2D position = new Point2D(
                    center.getX() + dx,
                    center.getY() + dy
                );

                List<GameObject> snapshot = new ArrayList<>(objects);

                for (GameObject obj : snapshot) {

                    if (!obj.getPosition().equals(position)) {
                        continue;
                    }

                    // Wall transforma-se em CrackedWall
                    if (obj instanceof Wall) {
                        removeObject(obj);
                        addObject(new CrackedWall(position));
                    }

                    // Baba morre
                    else if (obj instanceof Baba) {
                        killPlayer();
                    }

                    // Remove os restantes objetos fisicos
                    else if (obj instanceof PhysicalObject) {
                        removeObject(obj);
                    }
                }
            }
        }

        // Remove a propria bomba
        removeObject(bomb);
    }

    public boolean movePlayer(Direction direction) {

        Point2D destination = player.getPosition().plus(direction.asVector());

        // Verifica se o movimento e possivel
        if (!canMoveInto(destination, direction, true, player)) {
            return false;
        }

        // Empurra os objetos que estejam no destino
        pushObjectsAt(destination, direction, true);
        updateRules();
        // Move o jogador

        if (invalidRules) {
            return false;
        }
        player.move(direction);

        moveGhosts(direction);
        // Processa interacoes na nova posicao
        processInteractions();

        return true;
    }

    private void moveGhosts(Direction playerDirection) {

        Direction ghostDirection = playerDirection.opposite();

        List<GameObject> snapshot = new ArrayList<>(objects);

        for (GameObject obj : snapshot) {

            if (!(obj instanceof Ghost)) {
                continue;
            }

            Ghost ghost = (Ghost) obj;

            Point2D destination =
                ghost.getPosition().plus(ghostDirection.asVector());

            // Verifica se o Ghost pode chegar a posicao
            if (!canMoveInto(destination, ghostDirection, false, ghost)) {
                continue;
            }

            // Empurra os objetos que estejam no destino
            pushObjectsAt(destination, ghostDirection, false);

            // Atualiza a direcao e a posicaio do Ghost
            ghost.setDirection(playerDirection);
            ghost.setPosition(destination);
        }
    }
    private boolean canMoveInto(Point2D position, Direction direction, boolean direct, GameObject moving) {

        if (!isInside(position)) {
            return false;
        }

        List<GameObject> objectsAtPosition = new ArrayList<>(objects);

        for (GameObject obj : objectsAtPosition) {

            if (!obj.getPosition().equals(position)) {
                continue;
            }
            if (moving instanceof Ghost && obj instanceof Wall) {
                continue;
            }

            // Primeiro verificamos se pode ser empurrado
            if (obj instanceof Pushable) {

                if (!((Pushable) obj).canBePushed(this, direction, direct)) {

                    // Se não pode ser empurrado, verificamos se bloqueia
                    if (obj instanceof Blockable &&
                        ((Blockable) obj).blocksEntry(this)) {
                        return false;
                    }

                    continue;
                }

                Point2D nextPosition =
                    position.plus(direction.asVector());

                if (!canMoveInto(nextPosition, direction, false, obj)) {
                    return false;
                }
            }

            // Objetos que não são empurráveis
            else if (obj instanceof Blockable &&
                    ((Blockable) obj).blocksEntry(this)) {
                return false;
            }

            // Verifica se permite sobreposição
            if (obj instanceof Transposable &&
                !((Transposable) obj).canBeTransposed(this, moving)) {
                return false;
            }
            if (moving instanceof Acid && obj instanceof Rock) {
                 continue;
            }
            
        }

        return true;
    }

    private void pushObjectsAt(Point2D position, Direction direction, boolean direct) {

        List<GameObject> objectsAtPosition = new ArrayList<>(objects);

        for (GameObject obj : objectsAtPosition) {

            if (!objects.contains(obj) ||
                !obj.getPosition().equals(position)) {
                continue;
            }

            if (obj instanceof Pushable &&
                ((Pushable) obj).canBePushed(this, direction, direct)) {

                Point2D nextPosition =
                    position.plus(direction.asVector());

                // Acid derrete qualquer Rock na posição para onde vai
                if (obj instanceof Acid) {
                    List<GameObject> snapshot = new ArrayList<>(objects);

                    for (GameObject next : snapshot) {
                        if (next instanceof Rock &&
                            next.getPosition().equals(nextPosition)) {
                            removeObject(next);
                        }
                    }
                }

                // Primeiro empurra os restantes objetos
                pushObjectsAt(nextPosition, direction, false);

                // Depois move este objeto
                obj.setPosition(nextPosition);

                // Informa o objeto de que foi empurrado
                ((Pushable) obj).onPushed(direct);
            }
        }
    }

}