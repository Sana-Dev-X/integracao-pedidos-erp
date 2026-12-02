package com.sanadev.integracao.web;
import com.sanadev.integracao.service.*;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.stream.Collectors;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(RecursoNaoEncontradoException.class) ProblemDetail notFound(RecursoNaoEncontradoException ex) { return problema(HttpStatus.NOT_FOUND, ex.getMessage()); }
    @ExceptionHandler(RegraNegocioException.class) ProblemDetail business(RegraNegocioException ex) { return problema(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage()); }
    @ExceptionHandler(MethodArgumentNotValidException.class) ProblemDetail validation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream().map(e -> e.getField() + ": " + e.getDefaultMessage()).collect(Collectors.joining("; "));
        return problema(HttpStatus.BAD_REQUEST, message);
    }
    private ProblemDetail problema(HttpStatus status, String message) { ProblemDetail p = ProblemDetail.forStatusAndDetail(status, message); p.setTitle(status.getReasonPhrase()); return p; }
}
