package objects;

import java.util.Objects;

import pt.iscte.poo.utils.Point2D;

//palavra que podemos usar numa regra
public final class WordTile extends GameObject implements Pushable {
    private final WordType type;

    //cria uma palavra do tipo indicado
    public WordTile(Point2D position, WordType type) {
        super(position, 20);
        this.type = Objects.requireNonNull(type);
    }

    //devolve o tipo de palavra que esta nesta casa
    public WordType getType() {
        return type;
    }

    //devolve o nome da imagem desta palavra
    @Override
    public String getName() {
        return type.getSpriteName();
    }
    //verifica se o objeto aceita um empurrao direto ou em cadeia
    @Override
    public boolean canBePushed(pt.iscte.poo.game.Room room, boolean direct) {
        return true;
    }
}
