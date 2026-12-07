package chess.domain;

public enum PieceType {
    KING(0, 'k', false, new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}}),
    QUEEN(9, 'q', true, new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}}),
    ROOK(5, 'r', true, new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}),
    BISHOP(3, 'b', true, new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}}),
    KNIGHT(2.5, 'n', false, new int[][]{{1, 2}, {2, 1}, {2, -1}, {1, -2}, {-1, -2}, {-2, -1}, {-2, 1}, {-1, 2}}),
    PAWN(1, 'p', false, new int[0][]);

    private final double score;
    private final char fenChar;
    private final boolean sliding;
    private final int[][] directions;

    PieceType(double score, char fenChar, boolean sliding, int[][] directions) {
        this.score = score;
        this.fenChar = fenChar;
        this.sliding = sliding;
        this.directions = directions;
    }

    public double score() {
        return score;
    }

    public char fenChar() {
        return fenChar;
    }

    boolean isSliding() {
        return sliding;
    }

    int[][] directions() {
        return directions;
    }

    public static PieceType fromFenChar(char c) {
        char lower = Character.toLowerCase(c);
        for (PieceType type : values()) {
            if (type.fenChar == lower) {
                return type;
            }
        }
        throw new IllegalArgumentException("잘못된 기물 문자입니다: " + c);
    }
}
