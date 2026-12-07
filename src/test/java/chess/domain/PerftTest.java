package chess.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PerftTest {

    private static void assertPerft(String fen, long... expected) {
        Position position = Fen.parse(fen);
        for (int depth = 1; depth <= expected.length; depth++) {
            assertThat(Perft.count(position, depth)).as("depth %d of %s", depth, fen).isEqualTo(expected[depth - 1]);
        }
    }

    @Test
    void 시작_국면() {
        assertPerft(Fen.INITIAL, 20, 400, 8902, 197281);
    }

    @Test
    void 키위피트() {
        assertPerft("r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1", 48, 2039, 97862);
    }

    @Test
    void 포지션3_앙파상과_핀() {
        assertPerft("8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1", 14, 191, 2812, 43238);
    }

    @Test
    void 포지션5_승급() {
        assertPerft("rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8", 44, 1486, 62379);
    }
}
