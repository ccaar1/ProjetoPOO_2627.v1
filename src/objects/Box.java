package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public final class Box extends PhysicalObject implements Pushable {

    //coloca a caixa na casa indicada
    public Box(Point2D position) {
        super(position);
    }


    //devolve o nome da imagem
    @Override
    public String getName() {
        return "box";
    }

    //a caixa so pode ser empurrada com BOX IS MOVE
    @Override
    public boolean canBePushed(Room room, boolean direct) {
        return room.hasProperty(BoxProperty.MOVE) && !room.hasProperty(BoxProperty.STOP)
                && !room.hasHoleAt(getPosition());
    }

    //STOP bloqueia a passagem, exceto se a caixa estiver a tapar um buraco
    @Override
    public boolean canBeTraversed(Room room, GameObject moving) { //
        return !room.hasProperty(BoxProperty.STOP)
                || (!(moving instanceof Ghost) && room.hasHoleAt(getPosition()));
    }
}
