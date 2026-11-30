package objects;

import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Point2D;

public class CrackedWall extends PhysicalObject implements Transposable {
    
    public CrackedWall(Point2D position) {
        super(position);
    }

    @Override
    public String getName() {
        return "cracked-wall";
    }



}
