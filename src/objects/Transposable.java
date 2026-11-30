package objects;

import pt.iscte.poo.game.Room;

public interface Transposable {

    //verifica se outro objeto pode ocupar esta casa sem deslocar este objeto
    boolean canBeTraversed(Room room, GameObject moving);
}
