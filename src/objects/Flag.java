package objects;
import pt.iscte.poo.utils.Point2D;

public class Flag extends PhysicalObject implements Movable {
    
    public Flag(Point2D position) {
        super(position);
    }

    @Override
    public String getName() {
        return "flag";
    }

}
