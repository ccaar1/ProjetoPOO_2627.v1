package objects;
import pt.iscte.poo.game.Room;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Point2D;

public abstract class GameObject implements ImageTile, Transposable {

    private Point2D position;

    public GameObject(Point2D position) {
        
        this.position = position;
    }

    
    public void setPosition(Point2D position) {

        this.position = position;
    }

    @Override
    public Point2D getPosition() {
        return position;
    }

    @Override
    public int getLayer() {
        return 0;
    }

    @Override
    public boolean canBeTransposed(Room room, GameObject moving) {
        return true;
    }

}
