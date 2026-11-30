package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public final class Bomb extends PhysicalObject implements Pushable {

    private static final int FUSE_TICKS = 10;
    private int ticksRemaining;

    //cria a bomba com o rastilho apagado
    public Bomb(Point2D position) {
        super(position);
    }

    //devolve o nome da imagem da bomba
    @Override
    public String getName() {
        return "bomb";
    }

    //a bomba aceita empurroes diretos e indiretos
    @Override
    public boolean canBePushed(Room room, boolean direct) {
        return true;
    }

    //acende o rastilho no primeiro empurrao direto do Baba
    @Override
    public void onPushed(boolean direct) {
        if (direct && ticksRemaining == 0) {
            ticksRemaining = FUSE_TICKS;
        }
    }

    //desconta um tick ao rastilho e devolve true quando chega a zero
    public boolean advanceFuse() {
        return ticksRemaining > 0 && --ticksRemaining == 0;
    }
}
