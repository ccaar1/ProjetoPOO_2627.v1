package objects;

import pt.iscte.poo.utils.Point2D;

//classe base dos objetos fisicos que aparecem depois da grelha
public abstract class PhysicalObject extends GameObject {
    //coloca o objeto acima do terreno
    protected PhysicalObject(Point2D position) {
        super(position, 15);
    }
}