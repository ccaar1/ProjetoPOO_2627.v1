package objects;

import pt.iscte.poo.utils.Point2D;

//pedra que o Baba pode empurrar
public final class Rock extends PhysicalObject implements Pushable {
    //coloca a pedra na casa indicada
    public Rock(Point2D position) {
        super(position);
    }

    //devolve o nome da imagem
    @Override
    public String getName() {
        return "rock";
    }
    //verifica se o objeto aceita um empurrao direto ou em cadeia
    @Override
    public boolean canBePushed(pt.iscte.poo.game.Room room, boolean direct) {
        return true;
    }
}
