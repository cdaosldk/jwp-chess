package chess.service;

public class GameNotFoundException extends RuntimeException {

    public GameNotFoundException(long id) {
        super("존재하지 않는 대국입니다: " + id);
    }
}
