package objects;

import java.util.Locale;

import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class Baba extends GameObject {

    private String direction;

    //cria o Baba virado para a direita
    public Baba(Point2D position) {
        this(position, "r");
    }

    //cria o Baba com a direcao indicada no ficheiro
    public Baba(Point2D position, String direction) {
        super(position, 25);
        this.direction = direction;
    }

    //escolhe a imagem conforme o lado para onde o Baba esta virado
    @Override
    public String getName() {
        return "baba-" + direction;
    }

    //move o Baba e vira a imagem para o lado do movimento
    public void move(Direction direction) {
        setPosition(getPosition().plus(direction.asVector()));
        this.direction = direction.name().substring(0, 1).toLowerCase(Locale.ROOT);
    }
}
