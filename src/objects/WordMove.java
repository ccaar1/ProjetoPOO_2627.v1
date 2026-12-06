package objects;

import pt.iscte.poo.utils.Point2D;

public class WordMove extends WordProperty { //para adicionar palavra por exemplo KILL, basta criar uma classe WordKill que herda de WordProperty e passar BoxProperty.KILL no construtor

    public WordMove(Point2D position) {
        super(position, BoxProperty.MOVE); //alterar aqui
    }

    @Override
    public String getName() {
        return "word-move"; // e aqui
    }
}