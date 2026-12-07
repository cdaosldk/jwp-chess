package chess.domain;

public final class Fen {

    public static final String INITIAL = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    private Fen() {
    }

    public static Position parse(String fen) {
        String[] fields = fen.trim().split("\\s+");
        if (fields.length != 6) {
            throw new IllegalArgumentException("FEN 필드는 6개여야 합니다: " + fen);
        }
        Piece[] board = new Piece[64];
        String[] rows = fields[0].split("/", -1);
        if (rows.length != 8) {
            throw new IllegalArgumentException("FEN 랭크는 8개여야 합니다: " + fen);
        }
        for (int row = 0; row < 8; row++) {
            int rank = 7 - row;
            int file = 0;
            for (char c : rows[row].toCharArray()) {
                if (Character.isDigit(c)) {
                    file += c - '0';
                } else {
                    if (file > 7) {
                        throw new IllegalArgumentException("FEN 랭크가 너무 깁니다: " + fen);
                    }
                    board[rank * 8 + file++] = Piece.fromFenChar(c);
                }
            }
            if (file != 8) {
                throw new IllegalArgumentException("FEN 랭크 길이가 잘못되었습니다: " + fen);
            }
        }
        Color side;
        if (fields[1].equals("w")) {
            side = Color.WHITE;
        } else if (fields[1].equals("b")) {
            side = Color.BLACK;
        } else {
            throw new IllegalArgumentException("FEN 차례가 잘못되었습니다: " + fen);
        }
        Square enPassant = fields[3].equals("-") ? null : Square.of(fields[3]);
        return new Position(board, side, CastlingRights.parse(fields[2]), enPassant,
                Integer.parseInt(fields[4]), Integer.parseInt(fields[5]));
    }

    public static String format(Position position) {
        StringBuilder sb = new StringBuilder();
        for (int rank = 7; rank >= 0; rank--) {
            int empty = 0;
            for (int file = 0; file < 8; file++) {
                Square square = Square.at(file, rank);
                Piece piece = position.pieceAt(square).orElse(null);
                if (piece == null) {
                    empty++;
                    continue;
                }
                if (empty > 0) {
                    sb.append(empty);
                    empty = 0;
                }
                sb.append(piece.fenChar());
            }
            if (empty > 0) {
                sb.append(empty);
            }
            if (rank > 0) {
                sb.append('/');
            }
        }
        return sb.append(' ').append(position.sideToMove() == Color.WHITE ? 'w' : 'b')
                .append(' ').append(position.castlingRights().toFen())
                .append(' ').append(position.enPassantTarget().map(Square::toString).orElse("-"))
                .append(' ').append(position.halfmoveClock())
                .append(' ').append(position.fullmoveNumber())
                .toString();
    }
}
