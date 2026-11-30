package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public class Wall extends Terrain {

    //coloca a parede na casa indicada
    public Wall(Point2D position) {
        super(position, 10);
    }

    //devolve o nome da imagem
    @Override
    public String getName() {
        return "wall";
    }

    //so o fantasma pode atravessar uma parede
    @Override
    public boolean canBeTraversed(Room room, GameObject moving) {
        return moving instanceof Ghost;
    }
}
