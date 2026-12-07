package chess.dto;

import chess.domain.Color;

public class ResignRequest {

    private Color color;

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }
}
