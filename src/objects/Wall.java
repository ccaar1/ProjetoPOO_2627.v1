package objects;

import pt.iscte.poo.utils.Point2D;
import pt.iscte.poo.game.Room;

public class Wall extends Terrain implements Blockable {

    public Wall(Point2D position) {
        super(position);
    }

    @Override
    public String getName() {
        return "wall";
    }

    @Override
    public boolean blocksEntry(Room room) {
        return true;
    }

}
