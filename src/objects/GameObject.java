package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Point2D;

public abstract class GameObject implements ImageTile, Transposable {

    private Point2D position;
    private final int layer;

    //guarda a casa inicial e a camada do objeto
    protected GameObject(Point2D position, int layer) {
        this.position = position;
        this.layer = layer;
    }

    //atualiza a posicao que o jogo e a GUI usam
    public void setPosition(Point2D position) {
        this.position = position;
    }

    //devolve a posicao na grelha
    @Override
    public Point2D getPosition() {
        return position;
    }

    //devolve a camada em que a GUI desenha o objeto
    @Override
    public int getLayer() {
        return layer;
    }

    //por defeito os objetos podem partilhar a mesma casa
    @Override
    public boolean canBeTraversed(Room room, GameObject moving) {
        return true;
    }
}
