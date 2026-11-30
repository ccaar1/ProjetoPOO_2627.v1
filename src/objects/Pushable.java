package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public interface Pushable {

    //verifica se podemos empurrar o objeto com as regras atuais
    boolean canBePushed(Room room, boolean direct);

    //devolve a posicao atual
    Point2D getPosition();

    //muda a posicao depois de validar o empurrao
    void setPosition(Point2D position);

    //aplica os efeitos depois de confirmar o empurrao
    default void onPushed(boolean direct) {
    }
}
