package chess.controller;

import chess.dto.GameSummary;
import chess.dto.GameView;
import chess.dto.MoveRequest;
import chess.dto.ResignRequest;
import chess.service.ChessService;
import common.constants.ResponseCode;
import common.dto.CommonResponseDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final ChessService service;

    public GameController(ChessService service) {
        this.service = service;
    }

    @PostMapping
    public CommonResponseDto<GameView> create() {
        return ok(service.create());
    }

    @GetMapping
    public CommonResponseDto<List<GameSummary>> list() {
        return ok(service.list());
    }

    @GetMapping("/{id}")
    public CommonResponseDto<GameView> find(@PathVariable long id) {
        return ok(service.find(id));
    }

    @PostMapping("/{id}/moves")
    public CommonResponseDto<GameView> move(@PathVariable long id, @RequestBody MoveRequest request) {
        return ok(service.move(id, request));
    }

    @PostMapping("/{id}/resign")
    public CommonResponseDto<GameView> resign(@PathVariable long id, @RequestBody ResignRequest request) {
        return ok(service.resign(id, request.getColor()));
    }

    private static <T> CommonResponseDto<T> ok(T data) {
        return new CommonResponseDto.Builder<T>()
                .status(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .data(data)
                .build();
    }
}
