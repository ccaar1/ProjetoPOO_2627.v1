package objects;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class Ghost extends PhysicalObject implements Interactable {
    private Direction direction = Direction.LEFT;


    //criamos o ghost a olhar para a esquerda por defeito
    public Ghost(Point2D position) {
        this(position, Direction.LEFT);
    }

    //criamos o ghost com a posicao e a direcao
    public Ghost(Point2D position, Direction direction) {
        super(position);
        this.direction = direction;
    }

    @Override
    public String getName() {
        return "ghost-" + direction.name().toLowerCase().substring(0, 1);
    }

    @Override
    public int getLayer() {
        return 2;
    }

    @Override
    public void interact(GameObject visitor, Room room) {
        if (visitor instanceof Baba) {
            room.killPlayer();
        } else if (visitor instanceof Flag) {
            room.removeObject(visitor);
        }
    }

    public void setDirection(Direction d) {
        direction = d;
    }

}
