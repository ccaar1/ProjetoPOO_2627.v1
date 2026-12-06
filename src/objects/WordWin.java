package objects;

import pt.iscte.poo.utils.Point2D;

public class WordWin extends WordProperty {

    public WordWin(Point2D position) {
        super(position, BoxProperty.WIN);
    }

    @Override
    public String getName() {
        return "word-win";
    }
}