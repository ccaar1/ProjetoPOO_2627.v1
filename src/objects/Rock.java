package objects;
import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.game.Room;

public class Rock extends PhysicalObject implements Pushable {

    public Rock(Point2D position) {
        super(position);
    }
    

    @Override
    public boolean canBePushed(Room room, boolean direct) {
        return true;
    }

    @Override 
    public String getName() {
        return "rock";
    }
    


}
