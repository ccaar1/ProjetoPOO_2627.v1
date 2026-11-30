package objects;

import java.util.Locale;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public final class Ghost extends GameObject {
    private String facing;

    //cria o fantasma por cima do terreno e dos objetos
    public Ghost(Point2D position, String facing) {
        super(position, 24);
        this.facing = facing;
    }

    //escolhe a imagem com base na direcao atual
    public String getName() {
        return "ghost-" + facing;
    }

    //move o fantasma depois de validar a jogada
    public void move(Direction direction) {
        setPosition(getPosition().plus(direction.asVector()));
        facing = direction.name().substring(0, 1).toLowerCase(Locale.ROOT);
    }
}
