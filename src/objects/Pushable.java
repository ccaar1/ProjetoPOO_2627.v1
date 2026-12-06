package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;

public interface Pushable extends Movable { //em movable o objeto pode ter a sua posicao alterada. pushable é empurravel

    boolean canBePushed(Room room, Direction direction, boolean direct);

    default void onPushed(boolean direct) { //pushado direta ou indiretamente
    }
}
