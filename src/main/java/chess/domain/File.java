package chess.domain;

public enum File {
    A, B, C, D, E, F, G, H;

    public char letter() {
        return (char) ('a' + ordinal());
    }

    public static File of(char letter) {
        int index = letter - 'a';
        if (index < 0 || index >= values().length) {
            throw new IllegalArgumentException("잘못된 파일입니다: " + letter);
        }
        return values()[index];
    }
}
