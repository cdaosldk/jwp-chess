package chess.domain;

public final class Piece {

    private static final Piece[][] CACHE = new Piece[Color.values().length][PieceType.values().length];

    static {
        for (Color color : Color.values()) {
            for (PieceType type : PieceType.values()) {
                CACHE[color.ordinal()][type.ordinal()] = new Piece(color, type);
            }
        }
    }

    private final Color color;
    private final PieceType type;

    private Piece(Color color, PieceType type) {
        this.color = color;
        this.type = type;
    }

    public static Piece of(Color color, PieceType type) {
        return CACHE[color.ordinal()][type.ordinal()];
    }

    public static Piece fromFenChar(char c) {
        Color color = Character.isUpperCase(c) ? Color.WHITE : Color.BLACK;
        return of(color, PieceType.fromFenChar(c));
    }

    public Color color() {
        return color;
    }

    public PieceType type() {
        return type;
    }

    public char fenChar() {
        char c = type.fenChar();
        return color == Color.WHITE ? Character.toUpperCase(c) : c;
    }

    @Override
    public String toString() {
        return color + " " + type;
    }
}
