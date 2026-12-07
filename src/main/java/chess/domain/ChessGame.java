package chess.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 수 목록으로 결정되는 불변 대국. 50수 규칙, 3회 반복, 기물 부족은 자동 무승부로 처리한다.
 */
public final class ChessGame {

    private final List<Move> moves;
    private final List<Position> positions;
    private final Color resignedBy;
    private final Outcome outcome;

    private ChessGame(List<Move> moves, List<Position> positions, Color resignedBy) {
        this.moves = Collections.unmodifiableList(moves);
        this.positions = Collections.unmodifiableList(positions);
        this.resignedBy = resignedBy;
        this.outcome = resignedBy != null
                ? Outcome.won(Outcome.Status.RESIGNATION, resignedBy.opposite())
                : evaluate(positions);
    }

    public static ChessGame start() {
        return startingFrom(Position.initial());
    }

    /** 임의 국면에서 시작하는 대국. 테스트와 분석용이며 수 목록만으로는 재현되지 않는다. */
    public static ChessGame startingFrom(Position start) {
        List<Position> positions = new ArrayList<>();
        positions.add(start);
        return new ChessGame(new ArrayList<>(), positions, null);
    }

    public static ChessGame replay(List<Move> moves, Color resignedBy) {
        ChessGame game = start();
        for (Move move : moves) {
            game = game.play(move);
        }
        return resignedBy == null ? game : game.resign(resignedBy);
    }

    public ChessGame play(Move move) {
        requireInProgress();
        List<Move> nextMoves = new ArrayList<>(moves);
        nextMoves.add(move);
        List<Position> nextPositions = new ArrayList<>(positions);
        nextPositions.add(current().play(move));
        return new ChessGame(nextMoves, nextPositions, null);
    }

    public ChessGame resign(Color color) {
        requireInProgress();
        return new ChessGame(new ArrayList<>(moves), new ArrayList<>(positions), color);
    }

    public Position current() {
        return positions.get(positions.size() - 1);
    }

    public List<Move> moves() {
        return moves;
    }

    public Color resignedBy() {
        return resignedBy;
    }

    public Outcome outcome() {
        return outcome;
    }

    private void requireInProgress() {
        if (outcome.isFinished()) {
            throw new GameOverException("이미 끝난 대국입니다: " + outcome);
        }
    }

    private static Outcome evaluate(List<Position> positions) {
        Position current = positions.get(positions.size() - 1);
        if (current.legalMoves().isEmpty()) {
            return current.isInCheck()
                    ? Outcome.won(Outcome.Status.CHECKMATE, current.sideToMove().opposite())
                    : Outcome.draw(Outcome.Status.STALEMATE);
        }
        if (hasInsufficientMaterial(current)) {
            return Outcome.draw(Outcome.Status.INSUFFICIENT_MATERIAL);
        }
        if (current.halfmoveClock() >= 100) {
            return Outcome.draw(Outcome.Status.FIFTY_MOVE);
        }
        String key = current.repetitionKey();
        long occurrences = positions.stream().filter(p -> p.repetitionKey().equals(key)).count();
        if (occurrences >= 3) {
            return Outcome.draw(Outcome.Status.THREEFOLD_REPETITION);
        }
        return Outcome.inProgress();
    }

    private static boolean hasInsufficientMaterial(Position position) {
        int minors = 0;
        boolean onlyBishops = true;
        Boolean bishopsLight = null;
        boolean bishopsShareColor = true;
        for (java.util.Map.Entry<Square, Piece> entry : position.pieces().entrySet()) {
            PieceType type = entry.getValue().type();
            if (type == PieceType.KING) {
                continue;
            }
            if (type != PieceType.BISHOP && type != PieceType.KNIGHT) {
                return false;
            }
            minors++;
            if (type == PieceType.KNIGHT) {
                onlyBishops = false;
                continue;
            }
            boolean light = entry.getKey().isLight();
            if (bishopsLight != null && bishopsLight != light) {
                bishopsShareColor = false;
            }
            bishopsLight = light;
        }
        return minors <= 1 || (onlyBishops && bishopsShareColor);
    }
}
