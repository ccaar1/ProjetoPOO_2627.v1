package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public abstract class Word extends PhysicalObject
        implements Blockable, Pushable {

    public Word(Point2D position) {
        super(position);
    }

    @Override
    public boolean blocksEntry(Room room) {
        return true;
    }

    @Override
    public boolean canBePushed(Room room, Direction direction, boolean direct) {
        Point2D next = getPosition().plus(direction.asVector());

        return !room.hasWordAt(next);
    }
}