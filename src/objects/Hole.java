package objects;
import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.game.Room;

public class Hole extends PhysicalObject implements Transposable, Interactable {

    public Hole(Point2D position) {
        super(position);
    }

    @Override
    public String getName() {
        return "hole";
    }

    @Override 
    public boolean canBeTransposed(Room room, GameObject visitor) {
        return true;
    }

    public boolean isCovered(Room room) { //verifica se o buraco esta tapado por uma box
        for(GameObject obj : room.getObjects()) {
            if(obj instanceof Box && obj.getPosition().equals(getPosition())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void interact(GameObject visitor, Room room) {
        if (visitor instanceof Baba) {
            if (!isCovered(room)) {
                room.killPlayer();
            }
        }
        else if (visitor instanceof Box) {
            ((Box) visitor).plug();
        }
        else if (!(visitor instanceof Terrain)) {
            room.removeObject(visitor);
        }
    }

}
