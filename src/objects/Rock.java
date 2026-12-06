package objects;
import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;

public class Rock extends PhysicalObject implements Pushable {

    public Rock(Point2D position) {
        super(position);
    }
    

    @Override
    public boolean canBePushed(Room room, Direction direction, boolean direct) {
        return true;
    }

    @Override 
    public String getName() {
        return "rock";
    }
    


}
