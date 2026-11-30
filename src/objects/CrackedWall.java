package objects;

import pt.iscte.poo.utils.Point2D;

public class CrackedWall extends Terrain {
    
    //coloca a parede rachada na casa indicada
    public CrackedWall(Point2D position) {
        super(position, 10);
    }

    //devolve o nome da imagem
    @Override
    public String getName() {
        return "cracked-wall";
    }

}
