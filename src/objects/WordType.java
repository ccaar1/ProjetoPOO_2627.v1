package objects;

//palavras que podemos encontrar nos ficheiros dos niveis
//se quisermos adicionar uma palavra nova colocamos aqui no enum e o nome da sprite
public enum WordType {
    BOX("word-box"), IS("word-is"), WIN("word-win"),
    MOVE("word-move"), STOP("word-stop");

    private final String spriteName;

    //guarda o nome da imagem associado a cada constante
    WordType(String spriteName) {
        this.spriteName = spriteName;
    }

    //devolve o nome da imagem sem a extensao
    //é usado pela GUI para encontrar a imagem da
    public String getSpriteName() {
        return spriteName;
    }
}