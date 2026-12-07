package chess.domain;

public enum Rank {
    ONE, TWO, THREE, FOUR, FIVE, SIX, SEVEN, EIGHT;

    public int number() {
        return ordinal() + 1;
    }

    public static Rank of(char digit) {
        int index = digit - '1';
        if (index < 0 || index >= values().length) {
            throw new IllegalArgumentException("잘못된 랭크입니다: " + digit);
        }
        return values()[index];
    }
}
