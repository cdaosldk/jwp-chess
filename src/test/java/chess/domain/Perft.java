package chess.domain;

final class Perft {

    private Perft() {
    }

    static long count(Position position, int depth) {
        if (depth == 0) {
            return 1;
        }
        long nodes = 0;
        for (Move move : position.legalMoves()) {
            nodes += depth == 1 ? 1 : count(position.play(move), depth - 1);
        }
        return nodes;
    }
}
