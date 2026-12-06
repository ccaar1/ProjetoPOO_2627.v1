package objects;

import pt.iscte.poo.utils.Point2D;

public class WordMove extends WordProperty {

    public WordMove(Point2D position) {
        super(position, BoxProperty.MOVE);
    }

    @Override
    public String getName() {
        return "word-move";
    }
}