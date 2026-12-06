package objects;
import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;

public class Ghost extends PhysicalObject implements Interactable {
    private String direction = "l";
    public Ghost(Point2D position) {
        super(position);
    }

    @Override
    public String getName() {
        return "ghost-" + direction;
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
        direction = d.opposite().toString().toLowerCase().substring(0, 1);
    }

}
