package chess.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class SquareAndMoveTest {

    @Test
    void 칸을_이름으로_만들고_같은_칸은_동등하다() {
        Square e4 = Square.of("e4");

        assertThat(e4.file()).isEqualTo(File.E);
        assertThat(e4.rank()).isEqualTo(Rank.FOUR);
        assertThat(e4).isEqualTo(Square.of(File.E, Rank.FOUR));
        assertThat(e4.toString()).isEqualTo("e4");
    }

    @Test
    void 칸_이동은_보드_밖이면_비어_있다() {
        assertThat(Square.of("e4").offset(1, 2)).contains(Square.of("f6"));
        assertThat(Square.of("h8").offset(1, 0)).isEmpty();
        assertThat(Square.of("a1").offset(0, -1)).isEmpty();
    }

    @Test
    void 잘못된_칸은_거부한다() {
        assertThatThrownBy(() -> Square.of("i1")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Square.of("a9")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Square.of("e")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void UCI를_파싱하고_다시_만든다() {
        Move move = Move.parse("e7e8q");

        assertThat(move.from()).isEqualTo(Square.of("e7"));
        assertThat(move.to()).isEqualTo(Square.of("e8"));
        assertThat(move.promotion()).isEqualTo(PieceType.QUEEN);
        assertThat(move.toUci()).isEqualTo("e7e8q");
        assertThat(Move.parse("e2e4").toUci()).isEqualTo("e2e4");
        assertThat(Move.parse("e2e4")).isEqualTo(new Move(Square.of("e2"), Square.of("e4")));
    }

    @Test
    void 잘못된_UCI는_거부한다() {
        assertThatThrownBy(() -> Move.parse("e2")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Move.parse("e7e8k")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Move.parse("e7e8x")).isInstanceOf(IllegalArgumentException.class);
    }
}
