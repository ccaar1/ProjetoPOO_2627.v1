package objects;

import pt.iscte.poo.utils.Point2D;

public class Dirt extends Terrain { 

    //coloca a terra no fundo da casa
    public Dirt(Point2D position) {
        super(position, 5);
    }

    //devolve o nome da imagem
    @Override
    public String getName() {
        return "dirt";
    }

}
