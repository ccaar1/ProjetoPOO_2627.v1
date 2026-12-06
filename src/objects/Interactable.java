package objects;

import pt.iscte.poo.game.Room;

public interface Interactable { //interface que define a interacao entre objetos do jogo
    void interact(GameObject visitor, Room room);

}
