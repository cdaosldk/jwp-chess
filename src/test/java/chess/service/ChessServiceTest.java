package chess.service;

import chess.domain.Color;
import chess.domain.GameOverException;
import chess.domain.IllegalMoveException;
import chess.domain.Outcome;
import chess.dto.GameSummary;
import chess.dto.GameView;
import chess.dto.MoveRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class ChessServiceTest {

    @Autowired
    private ChessService service;

    private static MoveRequest move(String from, String to) {
        MoveRequest request = new MoveRequest();
        request.setFrom(from);
        request.setTo(to);
        return request;
    }

    private GameView play(long id, String... squares) {
        GameView view = null;
        for (int i = 0; i < squares.length; i += 2) {
            view = service.move(id, move(squares[i], squares[i + 1]));
        }
        return view;
    }

    @Test
    void 새_대국은_초기_배치로_시작한다() {
        GameView view = service.create();

        assertThat(view.getBoard()).hasSize(32);
        assertThat(view.getTurn()).isEqualTo(Color.WHITE);
        assertThat(view.getStatus()).isEqualTo(Outcome.Status.IN_PROGRESS);
        assertThat(view.getLegalMoves()).hasSize(20);
        assertThat(view.getMoves()).isEmpty();
    }

    @Test
    void 수를_두고_다시_불러와도_상태가_같다() {
        long id = service.create().getId();

        GameView played = play(id, "e2", "e4", "e7", "e5");
        GameView reloaded = service.find(id);

        assertThat(reloaded.getMoves()).containsExactly("e2e4", "e7e5");
        assertThat(reloaded.getTurn()).isEqualTo(Color.WHITE);
        assertThat(reloaded.getBoard().keySet()).isEqualTo(played.getBoard().keySet());
        assertThat(reloaded.getBoard().get("e4").getType().name()).isEqualTo("PAWN");
        assertThat(reloaded.getBoard()).doesNotContainKey("e2");
    }

    @Test
    void 불가능한_수는_거부되고_저장되지_않는다() {
        long id = service.create().getId();

        assertThatThrownBy(() -> service.move(id, move("e2", "e5"))).isInstanceOf(IllegalMoveException.class);
        assertThat(service.find(id).getMoves()).isEmpty();
    }

    @Test
    void 풀스_메이트는_체크메이트이고_흑이_이기며_이후_수는_거부된다() {
        long id = service.create().getId();

        GameView view = play(id, "f2", "f3", "e7", "e5", "g2", "g4", "d8", "h4");

        assertThat(view.getStatus()).isEqualTo(Outcome.Status.CHECKMATE);
        assertThat(view.getWinner()).isEqualTo(Color.BLACK);
        assertThat(view.isInCheck()).isTrue();
        assertThat(view.getLegalMoves()).isEmpty();
        assertThatThrownBy(() -> service.move(id, move("a2", "a3"))).isInstanceOf(GameOverException.class);
        assertThat(service.find(id).getMoves()).hasSize(4);
    }

    @Test
    void 기권하면_상대가_이기고_이후_수는_거부된다() {
        long id = service.create().getId();
        play(id, "e2", "e4");

        GameView view = service.resign(id, Color.BLACK);

        assertThat(view.getStatus()).isEqualTo(Outcome.Status.RESIGNATION);
        assertThat(view.getWinner()).isEqualTo(Color.WHITE);
        assertThat(service.find(id).getStatus()).isEqualTo(Outcome.Status.RESIGNATION);
        assertThatThrownBy(() -> service.move(id, move("e7", "e5"))).isInstanceOf(GameOverException.class);
        assertThatThrownBy(() -> service.resign(id, Color.WHITE)).isInstanceOf(GameOverException.class);
    }

    @Test
    void 목록은_최신_대국이_먼저이고_요약을_담는다() {
        long first = service.create().getId();
        play(first, "e2", "e4");
        long second = service.create().getId();

        List<GameSummary> list = service.list();

        assertThat(list.get(0).getId()).isEqualTo(second);
        assertThat(list.get(0).getMoveCount()).isZero();
        GameSummary firstSummary = list.stream().filter(s -> s.getId() == first).findFirst().get();
        assertThat(firstSummary.getMoveCount()).isEqualTo(1);
        assertThat(firstSummary.getStatus()).isEqualTo(Outcome.Status.IN_PROGRESS);
        assertThat(firstSummary.getWinner()).isNull();
        assertThat(firstSummary.getCreatedAt()).isNotNull();
    }

    @Test
    void 없는_대국은_찾을_수_없다() {
        assertThatThrownBy(() -> service.find(999_999L)).isInstanceOf(GameNotFoundException.class);
        assertThatThrownBy(() -> service.move(999_999L, move("e2", "e4"))).isInstanceOf(GameNotFoundException.class);
    }

    @Test
    void 잘못된_칸_이름은_거부된다() {
        long id = service.create().getId();

        assertThatThrownBy(() -> service.move(id, move("z9", "e4"))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.move(id, move(null, "e4"))).isInstanceOf(IllegalArgumentException.class);
    }
}
