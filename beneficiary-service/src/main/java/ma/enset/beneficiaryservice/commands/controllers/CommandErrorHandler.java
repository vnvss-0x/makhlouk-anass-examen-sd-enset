package ma.enset.beneficiaryservice.commands.controllers;

import org.axonframework.commandhandling.CommandExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Business rule violations raised by the aggregate are returned as 400 with their message. */
@RestControllerAdvice
public class CommandErrorHandler {
    @ExceptionHandler({CommandExecutionException.class, IllegalArgumentException.class, IllegalStateException.class})
    public ProblemDetail handle(RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }
}
