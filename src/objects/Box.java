package objects;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public class Box extends PhysicalObject implements Pushable {

    public Box(Point2D position) {
        super(position);
    }

    @Override
    public String getName() {
        return "box";
    }

    @Override
    public boolean canBePushed(Room room, boolean direct) {
        return true;
    }

    


}
