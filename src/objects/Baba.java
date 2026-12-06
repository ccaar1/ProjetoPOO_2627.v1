package objects;

import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;


public class Baba extends GameObject {


    private Direction direction = Direction.RIGHT;

    public Baba(Point2D position) {
        super(position);
    }

    public Baba(Point2D position, Direction direction) {
        super(position);
        this.direction = direction;
    }

    @Override
    public String getName() {
        return "baba-" + direction.name().toLowerCase().substring(0, 1);
    }

    public void setDirection(Direction d) {
        direction = d; //muda a orientacao sem mover o baba
    }

    @Override
    public int getLayer() {
        return 2;
    }

    public void move(Direction d) { //inicialmente estava como random mas nao queremos isso, queremos que seja o jogador a controlar a personagem
        super.setPosition(super.getPosition().plus(d.asVector()));
        direction = d;

    }
}

//GameObject
//Word
//WordIs