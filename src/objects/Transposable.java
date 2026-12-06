package objects;

import pt.iscte.poo.game.Room;

public interface Transposable {
    boolean canBeTransposed(Room room, GameObject moving); //recebe o nivel e o objeto que se quer transpor

}