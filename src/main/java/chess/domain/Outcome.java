package chess.domain;

public final class Outcome {

    public enum Status {
        IN_PROGRESS, CHECKMATE, STALEMATE, FIFTY_MOVE, THREEFOLD_REPETITION, INSUFFICIENT_MATERIAL, RESIGNATION
    }

    private static final Outcome IN_PROGRESS = new Outcome(Status.IN_PROGRESS, null);

    private final Status status;
    private final Color winner;

    private Outcome(Status status, Color winner) {
        this.status = status;
        this.winner = winner;
    }

    public static Outcome inProgress() {
        return IN_PROGRESS;
    }

    public static Outcome draw(Status status) {
        return new Outcome(status, null);
    }

    public static Outcome won(Status status, Color winner) {
        return new Outcome(status, winner);
    }

    public Status status() {
        return status;
    }

    public Color winner() {
        return winner;
    }

    public boolean isFinished() {
        return status != Status.IN_PROGRESS;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Outcome)) {
            return false;
        }
        Outcome other = (Outcome) o;
        return status == other.status && winner == other.winner;
    }

    @Override
    public int hashCode() {
        return status.hashCode() * 31 + (winner == null ? 0 : winner.hashCode());
    }

    @Override
    public String toString() {
        return status + (winner == null ? "" : " (" + winner + ")");
    }
}
