package chess.persistence;

import chess.domain.Color;

import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OrderColumn;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** 대국은 수(UCI) 목록과 기권자만 저장하고, 나머지 상태는 재생으로 복원한다. */
@Entity
public class GameEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ElementCollection
    @OrderColumn
    private List<String> moves = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private Color resignedBy;

    private LocalDateTime createdAt;

    protected GameEntity() {
    }

    public GameEntity(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public List<String> getMoves() {
        return moves;
    }

    public Color getResignedBy() {
        return resignedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void addMove(String uci) {
        moves.add(uci);
    }

    public void resign(Color color) {
        this.resignedBy = color;
    }
}
