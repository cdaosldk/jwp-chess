package chess.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Position {

    private static final PieceType[] PROMOTIONS =
            {PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT};

    private final Piece[] board;
    private final Color sideToMove;
    private final CastlingRights castlingRights;
    private final Square enPassantTarget;
    private final int halfmoveClock;
    private final int fullmoveNumber;

    Position(Piece[] board, Color sideToMove, CastlingRights castlingRights,
             Square enPassantTarget, int halfmoveClock, int fullmoveNumber) {
        this.board = board;
        this.sideToMove = sideToMove;
        this.castlingRights = castlingRights;
        this.enPassantTarget = enPassantTarget;
        this.halfmoveClock = halfmoveClock;
        this.fullmoveNumber = fullmoveNumber;
    }

    public static Position initial() {
        return Fen.parse(Fen.INITIAL);
    }

    public Color sideToMove() {
        return sideToMove;
    }

    public CastlingRights castlingRights() {
        return castlingRights;
    }

    public Optional<Square> enPassantTarget() {
        return Optional.ofNullable(enPassantTarget);
    }

    public int halfmoveClock() {
        return halfmoveClock;
    }

    public int fullmoveNumber() {
        return fullmoveNumber;
    }

    public Optional<Piece> pieceAt(Square square) {
        return Optional.ofNullable(board[square.index()]);
    }

    public Map<Square, Piece> pieces() {
        Map<Square, Piece> pieces = new LinkedHashMap<>();
        for (int index = 0; index < 64; index++) {
            if (board[index] != null) {
                pieces.put(Square.atIndex(index), board[index]);
            }
        }
        return Collections.unmodifiableMap(pieces);
    }

    public boolean isInCheck() {
        Square king = kingSquare(sideToMove);
        return king != null && isAttacked(king, sideToMove.opposite());
    }

    public boolean isAttacked(Square square, Color by) {
        int file = square.file().ordinal();
        int rank = square.rank().ordinal();
        int pawnRank = rank - forward(by);
        for (int df = -1; df <= 1; df += 2) {
            if (pieceIs(Square.at(file + df, pawnRank), by, PieceType.PAWN)) {
                return true;
            }
        }
        for (PieceType type : PieceType.values()) {
            for (int[] direction : type.directions()) {
                int f = file + direction[0];
                int r = rank + direction[1];
                while (Square.at(f, r) != null) {
                    Piece found = board[r * 8 + f];
                    if (found != null) {
                        if (found.color() == by && found.type() == type) {
                            return true;
                        }
                        break;
                    }
                    if (!type.isSliding()) {
                        break;
                    }
                    f += direction[0];
                    r += direction[1];
                }
            }
        }
        return false;
    }

    public List<Move> legalMoves() {
        List<Move> legal = new ArrayList<>();
        for (Move move : pseudoLegalMoves()) {
            Position next = apply(move);
            Square king = next.kingSquare(sideToMove);
            if (king == null || !next.isAttacked(king, sideToMove.opposite())) {
                legal.add(move);
            }
        }
        return legal;
    }

    public Position play(Move move) {
        if (!legalMoves().contains(move)) {
            throw new IllegalMoveException("둘 수 없는 수입니다: " + move.toUci());
        }
        return apply(move);
    }

    public String repetitionKey() {
        String fen = Fen.format(this);
        return fen.substring(0, fen.indexOf(' ', fen.indexOf(' ', fen.indexOf(' ') + 1) + 1));
    }

    public double score(Color color) {
        double total = 0;
        int[] pawnsPerFile = new int[8];
        for (int index = 0; index < 64; index++) {
            Piece piece = board[index];
            if (piece != null && piece.color() == color && piece.type() == PieceType.PAWN) {
                pawnsPerFile[index % 8]++;
            }
        }
        for (int index = 0; index < 64; index++) {
            Piece piece = board[index];
            if (piece == null || piece.color() != color) {
                continue;
            }
            boolean doubledPawn = piece.type() == PieceType.PAWN && pawnsPerFile[index % 8] > 1;
            total += doubledPawn ? 0.5 : piece.type().score();
        }
        return total;
    }

    private boolean pieceIs(Square square, Color color, PieceType type) {
        return square != null && board[square.index()] == Piece.of(color, type);
    }

    private static int forward(Color color) {
        return color == Color.WHITE ? 1 : -1;
    }

    private Square kingSquare(Color color) {
        Piece king = Piece.of(color, PieceType.KING);
        for (int index = 0; index < 64; index++) {
            if (board[index] == king) {
                return Square.atIndex(index);
            }
        }
        return null;
    }

    private List<Move> pseudoLegalMoves() {
        List<Move> moves = new ArrayList<>();
        for (int index = 0; index < 64; index++) {
            Piece piece = board[index];
            if (piece == null || piece.color() != sideToMove) {
                continue;
            }
            Square from = Square.atIndex(index);
            if (piece.type() == PieceType.PAWN) {
                addPawnMoves(from, moves);
                continue;
            }
            addStepAndSlideMoves(from, piece.type(), moves);
            if (piece.type() == PieceType.KING) {
                addCastlingMoves(from, moves);
            }
        }
        return moves;
    }

    private void addStepAndSlideMoves(Square from, PieceType type, List<Move> moves) {
        for (int[] direction : type.directions()) {
            int f = from.file().ordinal() + direction[0];
            int r = from.rank().ordinal() + direction[1];
            while (Square.at(f, r) != null) {
                Piece target = board[r * 8 + f];
                if (target == null || target.color() != sideToMove) {
                    moves.add(new Move(from, Square.at(f, r)));
                }
                if (target != null || !type.isSliding()) {
                    break;
                }
                f += direction[0];
                r += direction[1];
            }
        }
    }

    private void addPawnMoves(Square from, List<Move> moves) {
        int file = from.file().ordinal();
        int rank = from.rank().ordinal();
        int step = forward(sideToMove);
        int startRank = sideToMove == Color.WHITE ? 1 : 6;
        Square one = Square.at(file, rank + step);
        if (one != null && board[one.index()] == null) {
            addPawnMove(from, one, moves);
            Square two = Square.at(file, rank + 2 * step);
            if (rank == startRank && board[two.index()] == null) {
                moves.add(new Move(from, two));
            }
        }
        for (int df = -1; df <= 1; df += 2) {
            Square target = Square.at(file + df, rank + step);
            if (target == null) {
                continue;
            }
            Piece occupant = board[target.index()];
            if ((occupant != null && occupant.color() != sideToMove) || target == enPassantTarget) {
                addPawnMove(from, target, moves);
            }
        }
    }

    private void addPawnMove(Square from, Square to, List<Move> moves) {
        int lastRank = sideToMove == Color.WHITE ? 7 : 0;
        if (to.rank().ordinal() != lastRank) {
            moves.add(new Move(from, to));
            return;
        }
        for (PieceType promotion : PROMOTIONS) {
            moves.add(new Move(from, to, promotion));
        }
    }

    private void addCastlingMoves(Square from, List<Move> moves) {
        int homeRank = sideToMove == Color.WHITE ? 0 : 7;
        if (from.file() != File.E || from.rank().ordinal() != homeRank || isInCheck()) {
            return;
        }
        Color enemy = sideToMove.opposite();
        Piece rook = Piece.of(sideToMove, PieceType.ROOK);
        if (castlingRights.canCastleKingSide(sideToMove) && board[homeRank * 8 + 7] == rook
                && isEmpty(5, homeRank) && isEmpty(6, homeRank)
                && !isAttacked(Square.at(5, homeRank), enemy) && !isAttacked(Square.at(6, homeRank), enemy)) {
            moves.add(new Move(from, Square.at(6, homeRank)));
        }
        if (castlingRights.canCastleQueenSide(sideToMove) && board[homeRank * 8] == rook
                && isEmpty(1, homeRank) && isEmpty(2, homeRank) && isEmpty(3, homeRank)
                && !isAttacked(Square.at(3, homeRank), enemy) && !isAttacked(Square.at(2, homeRank), enemy)) {
            moves.add(new Move(from, Square.at(2, homeRank)));
        }
    }

    private boolean isEmpty(int file, int rank) {
        return board[rank * 8 + file] == null;
    }

    private Position apply(Move move) {
        Piece[] next = board.clone();
        Piece moving = board[move.from().index()];
        boolean isPawn = moving.type() == PieceType.PAWN;
        int fromFile = move.from().file().ordinal();
        int fromRank = move.from().rank().ordinal();
        int toFile = move.to().file().ordinal();
        int toRank = move.to().rank().ordinal();
        boolean capture = board[move.to().index()] != null;

        next[move.from().index()] = null;
        if (isPawn && fromFile != toFile && !capture) {
            next[fromRank * 8 + toFile] = null;
            capture = true;
        }
        if (moving.type() == PieceType.KING && Math.abs(toFile - fromFile) == 2) {
            boolean kingSide = toFile > fromFile;
            next[fromRank * 8 + (kingSide ? 7 : 0)] = null;
            next[fromRank * 8 + (kingSide ? 5 : 3)] = Piece.of(sideToMove, PieceType.ROOK);
        }
        next[move.to().index()] = move.promotion() != null ? Piece.of(sideToMove, move.promotion()) : moving;

        Square nextEnPassant = isPawn && Math.abs(toRank - fromRank) == 2
                ? Square.at(fromFile, (fromRank + toRank) / 2) : null;
        return new Position(next, sideToMove.opposite(),
                castlingRights.afterMove(move.from(), move.to()), nextEnPassant,
                isPawn || capture ? 0 : halfmoveClock + 1,
                sideToMove == Color.BLACK ? fullmoveNumber + 1 : fullmoveNumber);
    }
}
