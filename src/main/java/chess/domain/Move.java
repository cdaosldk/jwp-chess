package chess.domain;

import java.util.Objects;

public final class Move {

    private final Square from;
    private final Square to;
    private final PieceType promotion;

    public Move(Square from, Square to, PieceType promotion) {
        this.from = Objects.requireNonNull(from);
        this.to = Objects.requireNonNull(to);
        this.promotion = promotion;
    }

    public Move(Square from, Square to) {
        this(from, to, null);
    }

    public static Move parse(String uci) {
        if (uci == null || (uci.length() != 4 && uci.length() != 5)) {
            throw new IllegalArgumentException("잘못된 UCI 수입니다: " + uci);
        }
        PieceType promotion = null;
        if (uci.length() == 5) {
            promotion = PieceType.fromFenChar(uci.charAt(4));
            if (promotion == PieceType.KING || promotion == PieceType.PAWN) {
                throw new IllegalArgumentException("승급할 수 없는 기물입니다: " + uci);
            }
        }
        return new Move(Square.of(uci.substring(0, 2)), Square.of(uci.substring(2, 4)), promotion);
    }

    public Square from() {
        return from;
    }

    public Square to() {
        return to;
    }

    public PieceType promotion() {
        return promotion;
    }

    public String toUci() {
        return from.toString() + to + (promotion == null ? "" : String.valueOf(promotion.fenChar()));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Move)) {
            return false;
        }
        Move other = (Move) o;
        return from == other.from && to == other.to && promotion == other.promotion;
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to, promotion);
    }

    @Override
    public String toString() {
        return toUci();
    }
}
