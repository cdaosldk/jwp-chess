package chess.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class ChessGameTest {

    private static List<Move> moves(String... ucis) {
        return Stream.of(ucis).map(Move::parse).collect(Collectors.toList());
    }

    @Test
    void 새_대국은_진행_중이다() {
        assertThat(ChessGame.start().outcome()).isEqualTo(Outcome.inProgress());
    }

    @Test
    void 풀스_메이트는_흑의_체크메이트_승리다() {
        ChessGame game = ChessGame.replay(moves("f2f3", "e7e5", "g2g4", "d8h4"), null);

        assertThat(game.outcome().status()).isEqualTo(Outcome.Status.CHECKMATE);
        assertThat(game.outcome().winner()).isEqualTo(Color.BLACK);
        assertThat(game.current().legalMoves()).isEmpty();
    }

    @Test
    void 끝난_대국에는_수를_둘_수_없다() {
        ChessGame game = ChessGame.replay(moves("f2f3", "e7e5", "g2g4", "d8h4"), null);

        assertThatThrownBy(() -> game.play(Move.parse("a2a3"))).isInstanceOf(GameOverException.class);
        assertThatThrownBy(() -> game.resign(Color.WHITE)).isInstanceOf(GameOverException.class);
    }

    @Test
    void 스테일메이트는_무승부다() {
        ChessGame game = ChessGame.startingFrom(Fen.parse("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1"));

        assertThat(game.outcome().status()).isEqualTo(Outcome.Status.STALEMATE);
        assertThat(game.outcome().winner()).isNull();
    }

    @Test
    void 기물이_부족하면_무승부다() {
        assertThat(ChessGame.startingFrom(Fen.parse("4k3/8/8/8/8/8/8/4K3 w - - 0 1")).outcome().status())
                .isEqualTo(Outcome.Status.INSUFFICIENT_MATERIAL);
        assertThat(ChessGame.startingFrom(Fen.parse("4k3/8/8/8/8/8/8/3BK3 w - - 0 1")).outcome().status())
                .isEqualTo(Outcome.Status.INSUFFICIENT_MATERIAL);
        assertThat(ChessGame.startingFrom(Fen.parse("4k3/8/8/8/8/8/8/3NK3 w - - 0 1")).outcome().status())
                .isEqualTo(Outcome.Status.INSUFFICIENT_MATERIAL);
        assertThat(ChessGame.startingFrom(Fen.parse("4kb2/8/8/8/8/8/8/2B1K3 w - - 0 1")).outcome().status())
                .isEqualTo(Outcome.Status.INSUFFICIENT_MATERIAL);
    }

    @Test
    void 반대_색_칸의_비숍_둘이나_룩이_있으면_무승부가_아니다() {
        assertThat(ChessGame.startingFrom(Fen.parse("4kb2/8/8/8/8/8/8/4KB2 w - - 0 1")).outcome())
                .isEqualTo(Outcome.inProgress());
        assertThat(ChessGame.startingFrom(Fen.parse("4k3/8/8/8/8/8/8/3RK3 w - - 0 1")).outcome())
                .isEqualTo(Outcome.inProgress());
    }

    @Test
    void 나이트를_왕복하면_3회_반복_무승부다() {
        List<Move> shuffle = moves("g1f3", "g8f6", "f3g1", "f6g8", "g1f3", "g8f6", "f3g1", "f6g8");

        ChessGame game = ChessGame.replay(shuffle, null);

        assertThat(game.outcome().status()).isEqualTo(Outcome.Status.THREEFOLD_REPETITION);
        assertThat(ChessGame.replay(shuffle.subList(0, 7), null).outcome()).isEqualTo(Outcome.inProgress());
    }

    @Test
    void 반칙수_없이_50수가_지나면_무승부다() {
        ChessGame game = ChessGame.startingFrom(Fen.parse("4k3/8/8/8/8/8/R7/4K3 w - - 99 80"));
        assertThat(game.outcome()).isEqualTo(Outcome.inProgress());

        ChessGame after = game.play(Move.parse("a2a3"));

        assertThat(after.outcome().status()).isEqualTo(Outcome.Status.FIFTY_MOVE);
    }

    @Test
    void 항복하면_상대가_이긴다() {
        ChessGame game = ChessGame.replay(moves("e2e4"), Color.BLACK);

        assertThat(game.outcome().status()).isEqualTo(Outcome.Status.RESIGNATION);
        assertThat(game.outcome().winner()).isEqualTo(Color.WHITE);
        assertThat(game.resignedBy()).isEqualTo(Color.BLACK);
    }

    @Test
    void 재생하면_같은_수_목록과_국면이_나온다() {
        List<Move> played = new ArrayList<>(moves("e2e4", "e7e5", "g1f3"));

        ChessGame game = ChessGame.replay(played, null);

        assertThat(game.moves()).isEqualTo(played);
        assertThat(Fen.format(game.current()))
                .isEqualTo("rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq - 1 2");
    }

    @Test
    void 불법수가_섞인_재생은_거부한다() {
        assertThatThrownBy(() -> ChessGame.replay(moves("e2e4", "e2e4"), null))
                .isInstanceOf(IllegalMoveException.class);
    }
}
