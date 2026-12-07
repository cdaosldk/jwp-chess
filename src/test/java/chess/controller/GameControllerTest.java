package chess.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GameControllerTest {

    @Autowired
    private MockMvc mvc;

    private long createGame() throws Exception {
        MvcResult result = mvc.perform(post("/api/games"))
                .andExpect(status().isOk())
                .andReturn();
        String body = result.getResponse().getContentAsString();
        return Long.parseLong(body.replaceAll(".*\"data\":\\{\"id\":(\\d+).*", "$1"));
    }

    private org.springframework.test.web.servlet.ResultActions move(long id, String json) throws Exception {
        return mvc.perform(post("/api/games/" + id + "/moves").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void 대국을_만들면_초기_상태를_돌려준다() throws Exception {
        mvc.perform(post("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.turn").value("WHITE"))
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.data.winner").doesNotExist())
                .andExpect(jsonPath("$.data.board.e1.type").value("KING"))
                .andExpect(jsonPath("$.data.board.e1.color").value("WHITE"))
                .andExpect(jsonPath("$.data.board.e4").doesNotExist())
                .andExpect(jsonPath("$.data.legalMoves", hasSize(20)))
                .andExpect(jsonPath("$.data.score.WHITE").value(38.0))
                .andExpect(jsonPath("$.data.score.BLACK").value(38.0));
    }

    @Test
    void 수를_두면_갱신된_상태를_돌려준다() throws Exception {
        long id = createGame();

        move(id, "{\"from\":\"e2\",\"to\":\"e4\",\"promotion\":null}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.turn").value("BLACK"))
                .andExpect(jsonPath("$.data.moves[0]").value("e2e4"))
                .andExpect(jsonPath("$.data.board.e4.type").value("PAWN"));

        mvc.perform(get("/api/games/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.moves", hasSize(1)));
    }

    @Test
    void 불가능한_수는_400이다() throws Exception {
        long id = createGame();

        move(id, "{\"from\":\"e2\",\"to\":\"e5\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void 없는_대국은_404이다() throws Exception {
        mvc.perform(get("/api/games/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
        move(999999, "{\"from\":\"e2\",\"to\":\"e4\"}").andExpect(status().isNotFound());
    }

    @Test
    void 잘못된_칸과_본문과_승급_기물은_400이다() throws Exception {
        long id = createGame();

        move(id, "{\"from\":\"z9\",\"to\":\"e4\"}").andExpect(status().isBadRequest());
        move(id, "{\"from\":\"e2\"}").andExpect(status().isBadRequest());
        move(id, "{not json").andExpect(status().isBadRequest());
        move(id, "{\"from\":\"e2\",\"to\":\"e4\",\"promotion\":\"DRAGON\"}").andExpect(status().isBadRequest());
        mvc.perform(get("/api/games/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void 풀스_메이트_후에는_수가_거부된다() throws Exception {
        long id = createGame();
        String[][] moves = {{"f2", "f3"}, {"e7", "e5"}, {"g2", "g4"}, {"d8", "h4"}};
        for (String[] m : moves) {
            move(id, "{\"from\":\"" + m[0] + "\",\"to\":\"" + m[1] + "\"}").andExpect(status().isOk());
        }

        mvc.perform(get("/api/games/" + id))
                .andExpect(jsonPath("$.data.status").value("CHECKMATE"))
                .andExpect(jsonPath("$.data.winner").value("BLACK"))
                .andExpect(jsonPath("$.data.inCheck").value(true));
        move(id, "{\"from\":\"a2\",\"to\":\"a3\"}")
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"status\":400")));
    }

    @Test
    void 기권하면_상대가_이기고_색이_없으면_400이다() throws Exception {
        long id = createGame();

        mvc.perform(post("/api/games/" + id + "/resign").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/games/" + id + "/resign").contentType(MediaType.APPLICATION_JSON).content("{\"color\":\"WHITE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("RESIGNATION"))
                .andExpect(jsonPath("$.data.winner").value("BLACK"));
    }

    @Test
    void 목록은_요약을_최신순으로_돌려준다() throws Exception {
        long older = createGame();
        long newer = createGame();

        mvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(newer))
                .andExpect(jsonPath("$.data[0].moveCount").value(0))
                .andExpect(jsonPath("$.data[0].status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.data[0].createdAt").exists());
        mvc.perform(get("/api/games/" + older)).andExpect(status().isOk());
    }

    @Test
    void 화면과_정적_파일을_제공한다() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/app.js")));
        mvc.perform(get("/app.js")).andExpect(status().isOk());
        mvc.perform(get("/style.css")).andExpect(status().isOk());
    }
}
