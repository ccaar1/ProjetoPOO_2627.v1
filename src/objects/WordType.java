package objects;

//palavras que podemos encontrar nos ficheiros dos niveis
public enum WordType {
    BOX("word-box"), IS("word-is"), WIN("word-win"),
    MOVE("word-move"), STOP("word-stop");

    private final String spriteName;

    //guarda o nome da imagem desta palavra
    WordType(String spriteName) {
        this.spriteName = spriteName;
    }

    //devolve o nome da imagem sem a extensao
    public String getSpriteName() {
        return spriteName;
    }
}