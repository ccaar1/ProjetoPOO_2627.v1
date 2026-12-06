package objects;
import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;

public class Bomb extends PhysicalObject implements Pushable, Tickable, Interactable {
    //
    private static final int TICKS = 10;
    private boolean lit = false;
    private int remainingTicks = TICKS;

    public Bomb(Point2D position) {
        super(position);
    }

    @Override
    public boolean canBePushed(Room room, Direction direction, boolean direct) {
        return true;
    }

    @Override
    public String getName() {
        return "bomb";
    }

    //implementacao de ticks

    public void onPushed(boolean direct) { //se empurrado, bomba acende
        if (direct) {
            lit = true;
        }
    }

    @Override
    public void interact(GameObject visitor, Room room) {
        if (visitor instanceof Baba) {
            room.killPlayer();
        }
    }

    public boolean isLit() { //a bomba esta acesa?
        return lit;
    }

    public void onTick(Room room) { //se acesa, decrementa ticks ate explodir
        if (lit) {
            remainingTicks--;
            if (remainingTicks <= 0) {
                explode(room);
            }
        }
    }

    private void explode(Room room) {
        room.explode(this);
    }

    

}
