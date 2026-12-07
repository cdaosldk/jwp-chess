package chess.service;

import chess.domain.ChessGame;
import chess.domain.Color;
import chess.domain.Move;
import chess.dto.GameSummary;
import chess.dto.GameView;
import chess.dto.MoveRequest;
import chess.persistence.GameEntity;
import chess.persistence.GameRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ChessService {

    private final GameRepository games;

    public ChessService(GameRepository games) {
        this.games = games;
    }

    public GameView create() {
        GameEntity entity = games.save(new GameEntity(LocalDateTime.now()));
        return new GameView(entity.getId(), replay(entity));
    }

    @Transactional(readOnly = true)
    public List<GameSummary> list() {
        return games.findAllByOrderByIdDesc().stream()
                .map(e -> new GameSummary(e.getId(), replay(e), e.getCreatedAt()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public GameView find(long id) {
        GameEntity entity = load(id);
        return new GameView(id, replay(entity));
    }

    public GameView move(long id, MoveRequest request) {
        GameEntity entity = load(id);
        Move move = request.toMove();
        ChessGame next = replay(entity).play(move);
        entity.addMove(move.toUci());
        return new GameView(id, next);
    }

    public GameView resign(long id, Color color) {
        if (color == null) {
            throw new IllegalArgumentException("기권할 색을 지정해야 합니다.");
        }
        GameEntity entity = load(id);
        ChessGame next = replay(entity).resign(color);
        entity.resign(color);
        return new GameView(id, next);
    }

    private GameEntity load(long id) {
        return games.findById(id).orElseThrow(() -> new GameNotFoundException(id));
    }

    private ChessGame replay(GameEntity entity) {
        List<Move> moves = entity.getMoves().stream().map(Move::parse).collect(Collectors.toList());
        return ChessGame.replay(moves, entity.getResignedBy());
    }
}
