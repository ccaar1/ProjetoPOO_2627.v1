package pt.iscte.poo.game;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import objects.*;
import pt.iscte.poo.utils.Point2D;

//deteta as regras ativas no jogo, como MOVE, STOP e WIN
public class Rules {
    private final Set<BoxProperty> properties = EnumSet.noneOf(BoxProperty.class);
    private boolean invalidRules;

    //atualiza as regras ativas no jogo, detetando frases do tipo BOX IS MOVE ou BOX IS WIN
    public void updateRules(List<GameObject> objects) {
        properties.clear(); //sempre que inicia a verificacao das regras, limpa as propriedades ativas

        for (GameObject obj : objects) {
            if (!(obj instanceof WordIs)) {
                continue;
            }
            Point2D isPosition = obj.getPosition();

            // Frase horizontal: BOX IS MOVE
            checkSentence(objects,
                new Point2D(isPosition.getX() - 1, isPosition.getY()),
                new Point2D(isPosition.getX() + 1, isPosition.getY())
            );

            // Frase vertical
            checkSentence(objects,
                new Point2D(isPosition.getX(), isPosition.getY() - 1),
                new Point2D(isPosition.getX(), isPosition.getY() + 1)
            );
        }

        //se precisarmos adicionar mais propriedades no futuro, podemos adicionar mais incompatibilidades aqui, por exemplo se quisermos que a propriedade KILL seja incompatível com a propriedade WIN, podemos adicionar mais um OR aqui
        invalidRules = (properties.contains(BoxProperty.STOP) && properties.contains(BoxProperty.MOVE)) || (properties.contains(BoxProperty.MOVE) && properties.contains(BoxProperty.WIN));
    }

    //verifica se o BOX está antes do IS e se uma palavra de propriedade está depois do IS
    private void checkSentence(List<GameObject> objects, Point2D before, Point2D after) {
        boolean hasBox = false;
        for (GameObject obj : objects) {
            if (obj instanceof WordBox && obj.getPosition().equals(before)) {
                hasBox = true;
                break;
            }
        }
        if (!hasBox) {
            return;
        }
        for (GameObject obj : objects) {
            if (obj instanceof WordProperty && obj.getPosition().equals(after)) {
                properties.add(((WordProperty) obj).getProperty());
            }
        }
    }

    // Returns true when the specified property is active.
    public boolean hasProperty(BoxProperty property) {
        return properties.contains(property);
    }

    // Returns true for MOVE+STOP or MOVE+WIN.
    public boolean hasInvalidRules() {
        return invalidRules;
    }
}