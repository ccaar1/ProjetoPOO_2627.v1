package objects;

import pt.iscte.poo.utils.Point2D;

public class WordStop extends WordProperty {

    public WordStop(Point2D position) {
        super(position, BoxProperty.STOP);
    }

    @Override
    public String getName() {
        return "word-stop";
    }
}