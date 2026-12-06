package objects;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.utils.Direction;

public class Acid extends PhysicalObject implements Pushable, Interactable {

    public Acid(Point2D position) {
        super(position);
    }

    @Override
    public String getName() {
        return "acid";
    }

    @Override 
    public boolean canBePushed(Room room, Direction direction, boolean direct) {
        return !direct;
    }


    @Override 
    public void interact(GameObject visitor, Room room) {
        if (visitor instanceof Baba) {
            room.killPlayer();
        }

        if (visitor instanceof Rock) {
        room.removeObject(visitor);
    }
    }

}
