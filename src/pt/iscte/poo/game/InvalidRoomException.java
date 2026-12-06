package pt.iscte.poo.game;

//ficheiro de excecao para quando a sala nao for valida
public class InvalidRoomException extends Exception {

    public InvalidRoomException(String message) {
        super(message);
    }

    public InvalidRoomException(String message, Throwable cause) {
        super(message, cause);
    }
}