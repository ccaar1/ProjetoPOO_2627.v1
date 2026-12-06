package objects;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public class Box extends PhysicalObject implements Pushable {
    private boolean plugged = false;

    public Box(Point2D position) {
        super(position);
    }

    @Override
    public String getName() {
        return "box";
    }

    public void plug() { //caso seja empurrado para um buraco, a box fica la presa
        plugged = true;
    }

    public boolean isPlugged() {
        return plugged;
    }

    @Override
    public boolean canBePushed(Room room, boolean direct) {
        return !plugged; //so pode ser empurrada se nao estiver presa num buraco
    }

    


}
