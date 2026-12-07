package chess.dto;

import chess.domain.Move;
import chess.domain.PieceType;
import chess.domain.Square;

public class MoveRequest {

    private String from;
    private String to;
    private PieceType promotion;

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public PieceType getPromotion() {
        return promotion;
    }

    public void setPromotion(PieceType promotion) {
        this.promotion = promotion;
    }

    /** 잘못된 칸 이름이면 IllegalArgumentException. */
    public Move toMove() {
        return new Move(Square.of(from), Square.of(to), promotion);
    }
}
