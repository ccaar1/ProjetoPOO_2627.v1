package objects;

import pt.iscte.poo.utils.Point2D;

public class CrackedWall extends Terrain implements Transposable {
    
    public CrackedWall(Point2D position) {
        super(position);
    }

    @Override
    public String getName() {
        return "cracked-wall";
    }



}
