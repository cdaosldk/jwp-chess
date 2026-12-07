package chess.domain;

public final class CastlingRights {

    private static final int WHITE_KING_SIDE = 1;
    private static final int WHITE_QUEEN_SIDE = 2;
    private static final int BLACK_KING_SIDE = 4;
    private static final int BLACK_QUEEN_SIDE = 8;

    public static final CastlingRights NONE = new CastlingRights(0);
    public static final CastlingRights ALL = new CastlingRights(15);

    private final int bits;

    private CastlingRights(int bits) {
        this.bits = bits;
    }

    public static CastlingRights parse(String fen) {
        if (fen.equals("-")) {
            return NONE;
        }
        int bits = 0;
        for (char c : fen.toCharArray()) {
            switch (c) {
                case 'K': bits |= WHITE_KING_SIDE; break;
                case 'Q': bits |= WHITE_QUEEN_SIDE; break;
                case 'k': bits |= BLACK_KING_SIDE; break;
                case 'q': bits |= BLACK_QUEEN_SIDE; break;
                default: throw new IllegalArgumentException("잘못된 캐슬링 권리입니다: " + fen);
            }
        }
        return new CastlingRights(bits);
    }

    public boolean canCastleKingSide(Color color) {
        return (bits & (color == Color.WHITE ? WHITE_KING_SIDE : BLACK_KING_SIDE)) != 0;
    }

    public boolean canCastleQueenSide(Color color) {
        return (bits & (color == Color.WHITE ? WHITE_QUEEN_SIDE : BLACK_QUEEN_SIDE)) != 0;
    }

    CastlingRights afterMove(Square from, Square to) {
        return new CastlingRights(bits & ~lostBits(from) & ~lostBits(to));
    }

    private static int lostBits(Square square) {
        switch (square.index()) {
            case 4: return WHITE_KING_SIDE | WHITE_QUEEN_SIDE;
            case 7: return WHITE_KING_SIDE;
            case 0: return WHITE_QUEEN_SIDE;
            case 60: return BLACK_KING_SIDE | BLACK_QUEEN_SIDE;
            case 63: return BLACK_KING_SIDE;
            case 56: return BLACK_QUEEN_SIDE;
            default: return 0;
        }
    }

    public String toFen() {
        if (bits == 0) {
            return "-";
        }
        return (canCastleKingSide(Color.WHITE) ? "K" : "")
                + (canCastleQueenSide(Color.WHITE) ? "Q" : "")
                + (canCastleKingSide(Color.BLACK) ? "k" : "")
                + (canCastleQueenSide(Color.BLACK) ? "q" : "");
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CastlingRights && ((CastlingRights) o).bits == bits;
    }

    @Override
    public int hashCode() {
        return bits;
    }

    @Override
    public String toString() {
        return toFen();
    }
}
