package pt.iscte.poo.game;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import objects.*;
import pt.iscte.poo.utils.*;

// Responsavel pela criacao dos objetos do jogo.
public final class GameObjectFactory {

    private static final Map<String, Function<Point2D, GameObject>> OBJECTS = new HashMap<>();
    private static final Map<Character, Function<Point2D, GameObject>> TERRAIN = new HashMap<>();
    private static final Map<String, BiFunction<Point2D, Direction, GameObject>> CHARACTERS = new HashMap<>();

    static {

        // Objetos normais
        //para adicionar um novo objeto, basta criar a classe do objeto e adicionar aqui no map OBJECTS, com o nome do objeto e a referencia para o construtor da classe
        OBJECTS.put("box", Box::new);
        OBJECTS.put("bomb", Bomb::new);
        OBJECTS.put("flag", Flag::new);
        OBJECTS.put("rock", Rock::new);
        OBJECTS.put("wordBox", WordBox::new);
        OBJECTS.put("wordIs", WordIs::new);
        OBJECTS.put("wordMove", WordMove::new);
        OBJECTS.put("wordStop", WordStop::new);
        OBJECTS.put("wordWin", WordWin::new);
        OBJECTS.put("acid", Acid::new);

        // Elementos de terreno
        TERRAIN.put('X', Wall::new);
        TERRAIN.put('x', CrackedWall::new);
        TERRAIN.put('H', Hole::new);
        TERRAIN.put('g', Grass::new);

        // Personagens jogaveis e NPCs
        CHARACTERS.put("baba", Baba::new);
        CHARACTERS.put("ghost", Ghost::new);
    }

    // Impede a instanciacao da classe Factory.
    private GameObjectFactory() {
    }

    //Cria um objeto normal a partir do seu nome e posicao.
    public static GameObject create(String name, Point2D position)throws InvalidRoomException {
        Function<Point2D, GameObject> constructor = OBJECTS.get(name);
        if (constructor == null) {
            throw new InvalidRoomException("Unknown object: " + name);
        }
        return constructor.apply(position);
    }

    //Cria um elemento de terreno a partir de um caracter.
    public static GameObject createTerrain(char tile, Point2D position) throws InvalidRoomException {
        if (tile == ' ') { // O espaco vazio representa apenas o Dirt
            return null;
        }
        Function<Point2D, GameObject> constructor = TERRAIN.get(tile);
        if (constructor == null) {
            throw new InvalidRoomException("Unknown map character: " + tile);
        }
        return constructor.apply(position);
    }

    // Verifica se o nome corresponde a uma personagem registada.
    public static boolean isCharacter(String name) {
        return CHARACTERS.containsKey(name);
    }

    // Cria uma personagem com uma posicao e uma direcao inicial.
    public static GameObject createCharacter(
            String name, Point2D position, String rawDirection)
            throws InvalidRoomException {

        BiFunction<Point2D, Direction, GameObject> constructor =
                CHARACTERS.get(name);

        if (constructor == null) {
            throw new InvalidRoomException("Unknown character: " + name);
        }

        Direction direction = parseDirection(rawDirection);

        return constructor.apply(position, direction);
    }

    // Converte a direcao do ficheiro num valor do enum Direction.
    private static Direction parseDirection(String raw)
            throws InvalidRoomException {

        switch (raw.trim()) {
            case "u": return Direction.UP;
            case "r": return Direction.RIGHT;
            case "d": return Direction.DOWN;
            case "l": return Direction.LEFT;
            default:
                throw new InvalidRoomException("Invalid character direction: " + raw);
        }
    }
}