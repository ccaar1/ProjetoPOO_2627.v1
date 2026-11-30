package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public final class Flag extends PhysicalObject implements Pushable {
    //coloca a bandeira na casa indicada
    public Flag(Point2D position) {
        super(position);
    }

    //devolve o nome da imagem
    @Override
    public String getName() {
        return "flag";
    }
    //o Baba entra na casa da bandeira e os outros objetos podem empurra-la
    @Override
    public boolean canBePushed(Room room, boolean direct) {
        return !direct;
    }
}
