package objects;
import pt.iscte.poo.utils.Point2D;

public abstract class PhysicalObject extends GameObject {
    
    public PhysicalObject(Point2D position) {
        super(position);
    }
    @Override
    public int getLayer() {
        return 1;
    }
}
