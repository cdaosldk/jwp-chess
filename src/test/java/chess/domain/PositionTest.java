package chess.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class PositionTest {

    @Test
    void 시작_국면의_점수는_양쪽_38점이다() {
        Position position = Position.initial();

        assertThat(position.score(Color.WHITE)).isEqualTo(38.0);
        assertThat(position.score(Color.BLACK)).isEqualTo(38.0);
    }

    @Test
    void 같은_파일의_폰은_각각_0점5로_계산한다() {
        Position position = Fen.parse("4k3/8/8/8/P7/P7/1P6/4K3 w - - 0 1");

        assertThat(position.score(Color.WHITE)).isEqualTo(0.5 + 0.5 + 1.0);
        assertThat(position.score(Color.BLACK)).isEqualTo(0.0);
    }

    @Test
    void FEN을_파싱하고_다시_출력한다() {
        String fen = "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1";

        assertThat(Fen.format(Fen.parse(fen))).isEqualTo(fen);
        assertThat(Fen.format(Position.initial())).isEqualTo(Fen.INITIAL);
    }

    @Test
    void 수를_두면_새_국면이_되고_원본은_그대로다() {
        Position start = Position.initial();

        Position next = start.play(Move.parse("e2e4"));

        assertThat(Fen.format(next)).isEqualTo("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1");
        assertThat(start.sideToMove()).isEqualTo(Color.WHITE);
        assertThat(next.pieceAt(Square.of("e4"))).contains(Piece.of(Color.WHITE, PieceType.PAWN));
        assertThat(next.pieceAt(Square.of("e2"))).isEmpty();
    }

    @Test
    void 불법수는_거부한다() {
        Position start = Position.initial();

        assertThatThrownBy(() -> start.play(Move.parse("e2e5"))).isInstanceOf(IllegalMoveException.class);
        assertThatThrownBy(() -> start.play(Move.parse("e7e5"))).isInstanceOf(IllegalMoveException.class);
    }

    @Test
    void 승급_기물을_고르지_않은_승급수는_불법이다() {
        Position position = Fen.parse("8/4P2k/8/8/8/8/8/4K3 w - - 0 1");

        assertThatThrownBy(() -> position.play(Move.parse("e7e8"))).isInstanceOf(IllegalMoveException.class);
        assertThat(Fen.format(position.play(Move.parse("e7e8n")))).startsWith("4N3/");
    }

    @Test
    void 체크_중에는_캐슬링할_수_없다() {
        Position position = Fen.parse("4r1k1/8/8/8/8/8/8/R3K2R w KQ - 0 1");

        assertThat(position.isInCheck()).isTrue();
        assertThat(position.legalMoves()).doesNotContain(Move.parse("e1g1"), Move.parse("e1c1"));
    }

    @Test
    void 지나가는_칸이_공격받으면_캐슬링할_수_없다() {
        Position position = Fen.parse("5rk1/8/8/8/8/8/8/R3K2R w KQ - 0 1");

        assertThat(position.legalMoves()).doesNotContain(Move.parse("e1g1"));
        assertThat(position.legalMoves()).contains(Move.parse("e1c1"));
    }

    @Test
    void 캐슬링하면_룩도_함께_움직인다() {
        Position after = Fen.parse("4k3/8/8/8/8/8/8/R3K2R w KQ - 0 1").play(Move.parse("e1g1"));

        assertThat(after.pieceAt(Square.of("f1"))).contains(Piece.of(Color.WHITE, PieceType.ROOK));
        assertThat(after.pieceAt(Square.of("h1"))).isEmpty();
        assertThat(after.castlingRights().canCastleQueenSide(Color.WHITE)).isFalse();
    }

    @Test
    void 앙파상은_다음_수에만_가능하고_잡힌_폰이_사라진다() {
        Position position = Fen.parse("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1");

        Position after = position.play(Move.parse("e5d6"));

        assertThat(after.pieceAt(Square.of("d5"))).isEmpty();
        assertThat(after.pieceAt(Square.of("d6"))).contains(Piece.of(Color.WHITE, PieceType.PAWN));
    }
}
