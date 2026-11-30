package objects;

import pt.iscte.poo.utils.Point2D;

public final class Hole extends Terrain {
    //coloca o buraco na casa indicada
    public Hole(Point2D position) {
        super(position, 10);
    }

    //devolve o nome da imagem
    @Override
    public String getName() {
        return "hole";
    }
}
