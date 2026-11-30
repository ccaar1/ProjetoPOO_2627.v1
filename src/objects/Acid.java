package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public final class Acid extends PhysicalObject implements Pushable {
    //coloca o acido na casa indicada
    public Acid(Point2D position) {
        super(position);
    }

    //devolve o nome da imagem do acido
    public String getName() {
        return "acid";
    }

    //so pode ser empurrado por outro objeto ou pelo fantasma
    public boolean canBePushed(Room room, boolean direct) {
        return !direct;
    }
}
