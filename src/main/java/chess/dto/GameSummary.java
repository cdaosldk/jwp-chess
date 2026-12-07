package chess.dto;

import chess.domain.ChessGame;
import chess.domain.Color;
import chess.domain.Outcome;

import java.time.LocalDateTime;

public class GameSummary {

    private final long id;
    private final Outcome.Status status;
    private final Color winner;
    private final int moveCount;
    private final LocalDateTime createdAt;

    public GameSummary(long id, ChessGame game, LocalDateTime createdAt) {
        this.id = id;
        this.status = game.outcome().status();
        this.winner = game.outcome().winner();
        this.moveCount = game.moves().size();
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public Outcome.Status getStatus() {
        return status;
    }

    public Color getWinner() {
        return winner;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
