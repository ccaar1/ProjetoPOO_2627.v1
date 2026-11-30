package objects;

import pt.iscte.poo.utils.Point2D;

public class Wall extends PhysicalObject implements Blockable {

    public Wall(Point2D position) {
        super(position);
    }

    @Override
    public String getName() {
        return "wall";
    }

    @Override
    public boolean blocksEntry() {
        return true;
    }

}
