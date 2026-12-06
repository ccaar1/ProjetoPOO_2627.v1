package objects;
import pt.iscte.poo.game.Room;
public interface Blockable { //util para nao ter de verificar constantmente se é objeto imovivel tipo wall ou 

        boolean blocksEntry(Room room); //verifica se o objeto bloqueia a entrada do jogador, ou seja, se é um objeto imovivel
}
