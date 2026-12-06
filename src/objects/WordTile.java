package objects;

import java.util.Objects;

import pt.iscte.poo.utils.Point2D;
//guarda a posição de cada palavra
//palavra que podemos usar numa regra
public final class WordTile extends GameObject implements Pushable {
    private final WordType type;

    //cria uma palavra do tipo indicado na posição definida e na camada 20
    public WordTile(Point2D position, WordType type) {
        super(position, 20);
        this.type = Objects.requireNonNull(type);
    }

    //devolve o tipo de palavra que esta nesta casa, usado pelo Room
    public WordType getType() {
        return type;
    }

    //devolve o nome da imagem desta palavra, usado pela GUI 
    @Override
    public String getName() {
        return type.getSpriteName();
    }
    //devolve true para empurrões diretos ou em cadeia
    //O Room é que faz as verificações de espaço e se a cadeia respeita as regras do jogo
    @Override
    public boolean canBePushed(pt.iscte.poo.game.Room room, boolean direct) {
        return true;
    }
}
