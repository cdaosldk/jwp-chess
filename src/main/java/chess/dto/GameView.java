package chess.dto;

import chess.domain.ChessGame;
import chess.domain.Color;
import chess.domain.Move;
import chess.domain.Outcome;
import chess.domain.Piece;
import chess.domain.PieceType;
import chess.domain.Position;
import chess.domain.Square;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GameView {

    public static class PieceView {
        private final Color color;
        private final PieceType type;

        PieceView(Piece piece) {
            this.color = piece.color();
            this.type = piece.type();
        }

        public Color getColor() {
            return color;
        }

        public PieceType getType() {
            return type;
        }
    }

    public static class MoveView {
        private final String from;
        private final String to;
        private final PieceType promotion;

        MoveView(Move move) {
            this.from = move.from().toString();
            this.to = move.to().toString();
            this.promotion = move.promotion();
        }

        public String getFrom() {
            return from;
        }

        public String getTo() {
            return to;
        }

        public PieceType getPromotion() {
            return promotion;
        }
    }

    private final long id;
    private final Map<String, PieceView> board = new LinkedHashMap<>();
    private final Color turn;
    private final Outcome.Status status;
    private final Color winner;
    private final boolean inCheck;
    private final List<MoveView> legalMoves;
    private final List<String> moves;
    private final Map<Color, Double> score = new EnumMap<>(Color.class);

    public GameView(long id, ChessGame game) {
        Position position = game.current();
        Outcome outcome = game.outcome();
        this.id = id;
        position.pieces().forEach((square, piece) -> board.put(square.toString(), new PieceView(piece)));
        this.turn = position.sideToMove();
        this.status = outcome.status();
        this.winner = outcome.winner();
        this.inCheck = position.isInCheck();
        this.legalMoves = outcome.isFinished()
                ? Collections.emptyList()
                : position.legalMoves().stream().map(MoveView::new).collect(Collectors.toList());
        this.moves = game.moves().stream().map(Move::toUci).collect(Collectors.toList());
        for (Color color : Color.values()) {
            score.put(color, position.score(color));
        }
    }

    public long getId() {
        return id;
    }

    public Map<String, PieceView> getBoard() {
        return board;
    }

    public Color getTurn() {
        return turn;
    }

    public Outcome.Status getStatus() {
        return status;
    }

    public Color getWinner() {
        return winner;
    }

    public boolean isInCheck() {
        return inCheck;
    }

    public List<MoveView> getLegalMoves() {
        return legalMoves;
    }

    public List<String> getMoves() {
        return moves;
    }

    public Map<Color, Double> getScore() {
        return score;
    }
}
