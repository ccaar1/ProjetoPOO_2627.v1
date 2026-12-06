package objects;
import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;

public class Flag extends PhysicalObject implements Pushable, Interactable {
    
    public Flag(Point2D position) {
        super(position);
    }

    @Override
    public String getName() {
        return "flag";
    }

    @Override
    public boolean canBePushed(Room room, Direction direction, boolean direct) {
        return !direct;
    }

    @Override
    public void interact(GameObject visitor, Room room) { //se quem ta a interagir e o baba, gg go next
        if(visitor instanceof Baba) {
            room.setLevelWon();
        }
       
    }

}
