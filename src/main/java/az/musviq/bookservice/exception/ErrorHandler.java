package az.musviq.bookservice.exception;

import az.musviq.bookservice.model.enums.ErrorEnums;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@ControllerAdvice
public class ErrorHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleException(NotFoundException ex) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(ex.getCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .header("X-Error-Message", ex.getMessage())
                .body(errorResponse);
    }



    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleException(HttpRequestMethodNotSupportedException ex) {
        ErrorResponse errorResponse=ErrorResponse.builder()
                .code("METHOD_NOT_ALLOWED")
                .message("Method not allowed:"+ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();
        return  ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(errorResponse);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleException(HttpMessageNotReadableException ex) {
        ErrorResponse errorResponse=ErrorResponse.builder()
                .code("Malformed Json request")
                .message("MALFORMED_JSON")
                .build();
        return  ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleException(MethodArgumentNotValidException exception) {
        List<String> errors = new ArrayList<>();

        exception.getFieldErrors().forEach(error -> errors.add(error.getDefaultMessage()));

        var response = ErrorResponse.builder()
                .code(ErrorEnums.VALIDATION_001.name())
                .message(ErrorEnums.VALIDATION_001.getMessage())
                .timestamp(LocalDateTime.now())
                .errors(errors)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler({BookAlreadyExistsException.class, CategoryAlreadyExistException.class,
    ConflictException.class, DuplicateBorrowException.class, InvalidBookDataException.class})
    public ResponseEntity<ErrorResponse> handleConflict(RuntimeException ex){
        var response = ErrorResponse.builder()
                .code(HttpStatus.CONFLICT.name())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(response);
    }

    @ExceptionHandler({Exception.class})
    public ResponseEntity<ErrorResponse> handleException() {
        ErrorResponse errorResponse=ErrorResponse.builder()
                .code(ErrorEnums.INVALID.name())
                .message(ErrorEnums.INVALID.getMessage())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorResponse);
    }





}
