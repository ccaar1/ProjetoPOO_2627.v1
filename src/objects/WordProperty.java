package objects;

import pt.iscte.poo.utils.Point2D;

public abstract class WordProperty extends Word {

    private BoxProperty property;

    public WordProperty(Point2D position, BoxProperty property) {
        super(position);
        this.property = property;
    }

    public BoxProperty getProperty() {
        return property;
    }
}