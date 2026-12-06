package objects;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.utils.Direction;

public class Box extends PhysicalObject implements Pushable, Blockable, Interactable {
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
    public boolean canBePushed(Room room,Direction direction, boolean direct) {
        return !plugged && room.hasProperty(BoxProperty.MOVE); //so pode ser empurrada se nao estiver presa num buraco
    }

    @Override
    public boolean blocksEntry(Room room) {
        return !plugged && room.hasProperty(BoxProperty.STOP);
    }

    @Override
    public void interact(GameObject visitor, Room room) {
        if (visitor instanceof Baba && room.hasProperty(BoxProperty.WIN)) {
            room.setLevelWon();
        }
    }

    


}
