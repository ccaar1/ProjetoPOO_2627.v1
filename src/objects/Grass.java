package objects;

import pt.iscte.poo.utils.Point2D;

public final class Grass extends Terrain {

    //coloca a relva por cima da terra
    public Grass(Point2D position) {
        super(position, 6);
    }

    //devolve o nome da imagem
    @Override
    public String getName() {
        return "grass";
    }
}
