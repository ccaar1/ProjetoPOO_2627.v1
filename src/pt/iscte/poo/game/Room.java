package pt.iscte.poo.game;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import objects.*;
import pt.iscte.poo.utils.*;
public class Room {

    private final List<GameObject> objects;
    private final Rules rules = new Rules();
    private String roomName;
    private Baba player;
    private int cols;
    private int rows;

    private boolean playerDead = false;
    private boolean levelWon = false;

    //cria uma sala inicialmente vazia, mas com uma lista de objetos para ir adicionando os objetos lidos do ficheiro
    public Room() {
        objects = new ArrayList<>();
    }

    //define o nome da sala, que e o mesmo do ficheiro lido
    private void setName(String name) {
        roomName = name;
    }

    //retorna o nome da sala
    public String getName() {
        return roomName;
    }

    //adiciona um objeto a lista de objetos da sala
    public void addObject(GameObject obj) {
        objects.add(obj);
    }

    //retorna a lista de objetos da sala
    public List<GameObject> getObjects() {
        return objects;
    }

    //cria uma sala com base no conteudo do ficheiro
    public static Room readRoom(File f) throws FileNotFoundException, InvalidRoomException {
        Room r = new Room();
        r.setName(f.getName());

        try (Scanner scanner = new Scanner(f)) {
            if (!scanner.hasNextLine()) {
                throw new InvalidRoomException("Empty room file: " + f.getName());
            }

            String dimensions = scanner.nextLine(); // dimensoes do nivel
            String[] values = dimensions.split(",", -1); // separa as dimensoes em colunas e linhas
            if (values.length != 2) {
                throw new InvalidRoomException("Invalid dimensions in " + f.getName());
            }
            try {
                r.cols = Integer.parseInt(values[0].trim()); // primeiro valor de (a, b) string para int
                r.rows = Integer.parseInt(values[1].trim()); // segundo valor de (a, b) string para int
            } catch (NumberFormatException e) {
                throw new InvalidRoomException("Non-integer room dimensions", e);
            }
            if (r.cols <= 0 || r.rows <= 0) {
                throw new InvalidRoomException("Room dimensions must be positive");
            }

            for (int y = 0; y < r.rows; y++) {// percorre as n linhas declaradas nas dimensoes do ficheiro
                if (!scanner.hasNextLine()) {
                    throw new InvalidRoomException("Missing map row: " + y);
                }
                String linha = scanner.nextLine();
                if (linha.length() != r.cols) {
                    throw new InvalidRoomException("Invalid map row length at row " + y);
                }
                // percorre as colunas da linha, transformando cada caracter num objeto
                for (int x = 0; x < r.cols; x++) {
                    char element = linha.charAt(x);
                    Point2D position = new Point2D(x, y);
                    r.addObject(new Dirt(position));
                    GameObject terrain = GameObjectFactory.createTerrain(element, position);
                    if (terrain != null) {
                        r.addObject(terrain);
                    }
                }
            }

            //depois de ler o mapa, le as linhas que declaram os objetos e as suas coordenadas
            while (scanner.hasNextLine()) {
                String linha = scanner.nextLine();
                if (linha.isBlank()) {
                    continue;
                }
                String[] dados = linha.split(",", -1); // separamos os dados com "," e o -1 indica que queremos todos os campos, mesmo que estejam vazios
                if (dados.length < 3) {
                    throw new InvalidRoomException("Invalid object entry: " + linha);
                }

                String nome = dados[0].trim();
                boolean character = GameObjectFactory.isCharacter(nome);
                if (dados.length != (character ? 4 : 3)) {  //equivalente a if (character && dados.length != 4 || !character && dados.length != 3) // as personagens tem mais um campo
                    throw new InvalidRoomException("Wrong field count for: " + nome);
                }
                int x;
                int y;
                try {
                    x = Integer.parseInt(dados[1].trim());// trim remove espacos em branco no inicio e no fim da string, e depois converte para int
                    y = Integer.parseInt(dados[2].trim());
                } catch (NumberFormatException e) {//catch usa o e para guardar a causa do erro
                    throw new InvalidRoomException(
                        "Invalid object coordinates: " + linha, e
                    );
                }
                Point2D position = new Point2D(x, y);

                if (!r.isInside(position)) { // Verifica se a posicao do objeto esta dentro da sala
                    throw new InvalidRoomException("Object outside room: " + linha);
                }

                GameObject object;

                // Delega a criacao do objeto ou personagem a factory
                if (character) {
                    object = GameObjectFactory.createCharacter(nome, position, dados[3]);
                } else {
                    object = GameObjectFactory.create(nome, position);
                }

                // Identifica e guarda a referencia para a personagem jogavel
                if (object instanceof Baba) {
                    if (r.player != null) { // Nao pode existir mais do que um Baba na sala
                        throw new InvalidRoomException("Room has more than one Baba");
                    }

                    r.player = (Baba) object;
                }

                r.addObject(object); // Adiciona o objeto criado a sala
            }

            // Verifica se a sala possui uma personagem jogavel
            if (r.player == null) {
                throw new InvalidRoomException("Room has no Baba");
            }

        } catch (FileNotFoundException e) {
            System.err.println("Room file not found: " + f.getPath());
            throw new InvalidRoomException("Room file not found: " + f.getPath(), e);
        }
        r.updateRules();
        return r;
    }

    public boolean isInside(Point2D position) { //verifica se a posicao esta dentro da sala, ou seja, se as coordenadas x e y estao dentro dos limites da sala
        return position.getX() >= 0 && position.getX() < cols && position.getY() >= 0 && position.getY() < rows;
    }

    public boolean isBlocked(Point2D position) { //verifica se a posicao esta bloqueada por algum objeto que bloqueia a entrada, ou seja, se algum objeto na posicao tem a propriedade Blockable e bloqueia a entrada do jogador
        for(GameObject obj : objects){
            if (obj instanceof Blockable && obj.getPosition().equals(position) && ((Blockable) obj).blocksEntry(this)) {
                return true;
            }
        }
        return false;
    }

    public boolean hasProperty(BoxProperty property) { //verifica se a propriedade esta presente no conjunto de propriedades da sala
        return rules.hasProperty(property);
    }

    public boolean hasWordAt(Point2D position) { //verifica se existe uma palavra na posicao dada, ou seja, se algum objeto na posicao tem a classe Word
        for (GameObject obj : objects) {
            if (obj instanceof Word && obj.getPosition().equals(position)) {
                return true;
            }
        }

        return false;
    }

    //atualiza as regras de acordo com a posicao das palavras
    public void updateRules() {
        rules.updateRules(objects);
    }

    //retorna os objetos que se encontram numa determinada posicao
    public List<GameObject> getObjectsAt(Point2D position) {
        List<GameObject> result = new ArrayList<>();
        for (GameObject obj : objects) {
            if (obj.getPosition().equals(position)) {
                result.add(obj);
            }
        }
        return result;
    }

    //verifica se existem regras incompativeis ativas
    public boolean hasInvalidRules() {
        return rules.hasInvalidRules();
    }

    //retorna a personagem controlada pelo jogador
    public Baba getPlayer() {
        return player;
    }

    //remove um objeto da lista de objetos da sala
    public void removeObject(GameObject obj) {
        objects.remove(obj);
    }

    //indica que o jogador morreu
    public void killPlayer() {
        playerDead = true;
    }

    //verifica se o jogador morreu
    public boolean isPlayerDead() {
        return playerDead;
    }

    //indica que o objetivo do nivel foi atingido
    public void setLevelWon() {
        levelWon = true;
    }

    //verifica se o objetivo do nivel foi atingido
    public boolean isLevelWon() {
        return levelWon;
    }

    //processa as interacoes entre objetos que ocupam a mesma posicao
    public void processInteractions() {
        List<GameObject> snapshot = new ArrayList<>(objects); //copia da lista porque os objetos podem ser removidos durante as interacoes
        for (GameObject obj : snapshot) {
            if (!(obj instanceof Interactable)) {
                continue;
            }
            for (GameObject visitor : snapshot) {
                //impede que um objeto interaja consigo mesmo ou com objetos que ja foram removidos
                if (obj == visitor || !objects.contains(obj) || !objects.contains(visitor)) {
                    continue;
                }
                if (obj.getPosition().equals(visitor.getPosition())) {
                    ((Interactable) obj).interact(visitor, this);
                }
            }
        }
    }

    //processa a explosao de uma bomba nas oito posicoes adjacentes
    public void explode(Bomb bomb) {
        Point2D center = bomb.getPosition();
        List<GameObject> affected = new ArrayList<>();
        for (Point2D position : center.getWideNeighbourhoodPoints()) {
            affected.addAll(getObjectsAt(position));
        }
        //verifica o tipo de cada objeto afetado pela explosao
        for (GameObject obj : affected) {
            if (!objects.contains(obj)) {
                continue;
            }
            //a parede transforma-se numa parede rachada
            if (obj instanceof Wall) {
                Point2D position = obj.getPosition();
                removeObject(obj);
                addObject(new CrackedWall(position));
            } else if (obj instanceof Baba) {
                killPlayer();
            } else if (obj instanceof PhysicalObject || obj instanceof Ghost) {
                //remove os restantes objetos fisicos e os fantasmas
                removeObject(obj);
            }
        }
        removeObject(bomb);
        updateRules(); //a explosao pode ter destruido palavras
    }

    //tenta movimentar o jogador e depois movimenta os fantasmas
    public boolean movePlayer(Direction direction) {
        if (!tryMove(player, direction, true)) {
            return false;
        }
        player.setDirection(direction);
        updateRules(); //atualiza as regras antes de processar as interacoes
        if (hasInvalidRules()) {
            return true;
        }
        processInteractions();
        updateRules(); //as interacoes podem ter destruido palavras
        if (playerDead || levelWon || hasInvalidRules()) {
            return true;
        }
        moveGhosts(direction);
        updateRules(); //os NPCs tambem podem movimentar palavras
        if (hasInvalidRules()) {
            return true;
        }
        processInteractions();
        updateRules();
        return true;
    }

    //movimenta os fantasmas na direcao contraria ao movimento do jogador
    private void moveGhosts(Direction playerDirection) {
        Direction ghostDirection = playerDirection.opposite();
        List<GameObject> snapshot = new ArrayList<>(objects);
        for (GameObject obj : snapshot) {

            if (!objects.contains(obj) || !(obj instanceof Ghost)) {
                continue;
            }
            Ghost ghost = (Ghost) obj;
            //os empurroes do fantasma sao considerados indiretos
            if (tryMove(ghost, ghostDirection)) {
                ghost.setDirection(ghostDirection);//atualiza a orientacao do ghost de acordo com o seu movimento
            }
        }
    }

    //guarda as alteracoes de um movimento antes de as executar
    private static class MovePlan {
        private final Map<GameObject, Point2D> moves = new LinkedHashMap<>(); //mantem a ordem dos movimentos
        private final Map<GameObject, Boolean> pushed = new IdentityHashMap<>(); //guarda se o empurrao foi direto ou indireto
        private final Set<GameObject> melted = new LinkedHashSet<>(); //objetos que vao ser derretidos
        private final Set<GameObject> visiting = Collections.newSetFromMap(new IdentityHashMap<>()); //evita ciclos na recursividade
    }

    //permite que outros objetos tentem movimentar-se sem provocar empurroes diretos
    public boolean tryMove(GameObject moving, Direction direction) {
        return tryMove(moving, direction, false);
    }

    //valida todo o movimento antes de alterar as posicoes dos objetos
    private boolean tryMove(GameObject moving, Direction direction, boolean direct) {
        if (!objects.contains(moving)) {
            return false;
        }
        MovePlan plan = new MovePlan();
        if (!canMoveInto(moving, direction, direct, plan)) {
            return false;
        }
        pushObjectsAt(plan);
        return true;
    }

    //verifica recursivamente se o movimento e todos os empurroes sao possiveis
    private boolean canMoveInto(GameObject moving, Direction direction, boolean direct, MovePlan plan) {
        if (plan.melted.contains(moving) || plan.moves.containsKey(moving)) {
            return true;
        }
        if (!plan.visiting.add(moving)) {
            return false;
        }
        Point2D destination = moving.getPosition().plus(direction.asVector());
        if (!isInside(destination)) {
            return false;
        }
        for (GameObject obj : getObjectsAt(destination)) {
            //ignora objetos que ja vao ser movimentados ou derretidos
            if (obj == moving || plan.melted.contains(obj) || plan.moves.containsKey(obj)) {
                continue;
            }
            //verifica se o objeto que se movimenta consegue derreter o objeto no destino
            if (moving instanceof Acid && obj instanceof Rock) {
                plan.melted.add(obj);
                continue;
            }
            //verifica se o objeto que se movimenta vai ser derretido pelo objeto no destino
            if (obj instanceof Acid && moving instanceof Rock) {
                plan.melted.add(moving);
                plan.visiting.remove(moving);
                return true;
            }

            if (moving instanceof Ghost && obj instanceof Flag) { //excecao para o ghost atravessar a flag e falhar o objetivo do nivel
                continue;
            }
            
            //verifica se o objeto no destino pode ser empurrado
            if (obj instanceof Pushable && ((Pushable) obj).canBePushed(this, direction, direct)) {
                if (!canMoveInto(obj, direction, false, plan)) {
                    return false;
                }
                plan.pushed.put(obj, direct);
                continue;
            }
            //o fantasma consegue atravessar paredes
            if (moving instanceof Ghost && obj instanceof Wall) {
                continue;
            }
            //verifica se o objeto bloqueia a entrada
            if (obj instanceof Blockable && ((Blockable) obj).blocksEntry(this)) {
                return false;
            }
            //verifica se o objeto permite a sobreposicao com o objeto que se movimenta
            if (obj instanceof Transposable && !((Transposable) obj).canBeTransposed(this, moving)) {
                return false;
            }
        }
        plan.visiting.remove(moving); //remove o objeto da lista de visitados para permitir que outros objetos possam tentar empurra-lo
        if (!plan.melted.contains(moving)) {
            plan.moves.put(moving, destination);
        }
        return true;
    }

    //executa as alteracoes guardadas no plano de movimento
    private void pushObjectsAt(MovePlan plan) {
        //primeiro derrete os objetos para que estes nao bloqueiem os restantes movimentos
        for (GameObject obj : plan.melted) {
            if (objects.contains(obj)) {
                removeObject(obj);
            }
        }
        //movimenta os objetos mais distantes primeiro
        for (Map.Entry<GameObject, Point2D> entry : plan.moves.entrySet()) {
            GameObject obj = entry.getKey();
            if (!objects.contains(obj)) {
                continue;
            }
            obj.setPosition(entry.getValue());
            //informa o objeto de que foi empurrado e se o empurrao foi direto ou indireto
            if (plan.pushed.containsKey(obj)) {
                ((Pushable) obj).onPushed(plan.pushed.get(obj));
            }
        }
    }
}
