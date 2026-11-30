package objects;

import pt.iscte.poo.game.Room;

public interface Pushable extends Movable { //em movable o objeto pode ter a sua posicao alterada. pushable é empurravel

    boolean canBePushed(Room room, boolean direct);
}
