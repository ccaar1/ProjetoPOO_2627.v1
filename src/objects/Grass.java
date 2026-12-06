package objects;
import pt.iscte.poo.utils.Point2D;

public class Grass extends Terrain { 

    public Grass(Point2D position) {
        super(position);
    }

    @Override
    public String getName() {
        return "grass";
    }    
}
