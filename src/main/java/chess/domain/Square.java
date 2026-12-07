package chess.domain;

import java.util.Optional;

public final class Square {

    private static final Square[] ALL = new Square[64];

    static {
        for (int index = 0; index < 64; index++) {
            ALL[index] = new Square(File.values()[index % 8], Rank.values()[index / 8]);
        }
    }

    private final File file;
    private final Rank rank;

    private Square(File file, Rank rank) {
        this.file = file;
        this.rank = rank;
    }

    public static Square of(File file, Rank rank) {
        return ALL[rank.ordinal() * 8 + file.ordinal()];
    }

    public static Square of(String name) {
        if (name == null || name.length() != 2) {
            throw new IllegalArgumentException("잘못된 칸입니다: " + name);
        }
        return of(File.of(name.charAt(0)), Rank.of(name.charAt(1)));
    }

    static Square at(int fileIndex, int rankIndex) {
        if (fileIndex < 0 || fileIndex > 7 || rankIndex < 0 || rankIndex > 7) {
            return null;
        }
        return ALL[rankIndex * 8 + fileIndex];
    }

    static Square atIndex(int index) {
        return ALL[index];
    }

    public static Square[] all() {
        return ALL.clone();
    }

    public File file() {
        return file;
    }

    public Rank rank() {
        return rank;
    }

    public int index() {
        return rank.ordinal() * 8 + file.ordinal();
    }

    public Optional<Square> offset(int fileDelta, int rankDelta) {
        return Optional.ofNullable(at(file.ordinal() + fileDelta, rank.ordinal() + rankDelta));
    }

    boolean isLight() {
        return (file.ordinal() + rank.ordinal()) % 2 == 1;
    }

    @Override
    public String toString() {
        return "" + file.letter() + rank.number();
    }
}
