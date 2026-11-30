package objects;

import pt.iscte.poo.utils.Point2D;

//classe base dos elementos fixos da grelha
public abstract class Terrain extends GameObject {
    //coloca o terreno na camada indicada
    protected Terrain(Point2D position, int layer) {
        super(position, layer);
    }
}