package objects;
import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.game.Room;

public class Bomb extends PhysicalObject implements Pushable {

    public Bomb(Point2D position) {
        super(position);
    }

    @Override
    public boolean canBePushed(Room room, boolean direct) {
        return true;
    }

    @Override
    public String getName() {
        return "bomb";
    }

    //implementar ticks

}
