package chess.controller;

import chess.domain.GameOverException;
import chess.domain.IllegalMoveException;
import chess.service.GameNotFoundException;
import common.constants.ResponseCode;
import common.dto.CommonResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = GameController.class)
public class GameExceptionHandler {

    @ExceptionHandler(GameNotFoundException.class)
    public ResponseEntity<CommonResponseDto<Void>> notFound(GameNotFoundException e) {
        return respond(HttpStatus.NOT_FOUND, ResponseCode.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({IllegalMoveException.class, GameOverException.class, IllegalArgumentException.class})
    public ResponseEntity<CommonResponseDto<Void>> badRequest(RuntimeException e) {
        return respond(HttpStatus.BAD_REQUEST, ResponseCode.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<CommonResponseDto<Void>> unreadable(Exception e) {
        return respond(HttpStatus.BAD_REQUEST, ResponseCode.BAD_REQUEST, "요청 형식이 올바르지 않습니다.");
    }

    private static ResponseEntity<CommonResponseDto<Void>> respond(HttpStatus http, ResponseCode code, String message) {
        CommonResponseDto<Void> body = new CommonResponseDto.Builder<Void>()
                .status(code.getCode())
                .message(message)
                .build();
        return ResponseEntity.status(http).body(body);
    }
}
