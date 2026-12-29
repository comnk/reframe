package com.example.reframe;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.example.reframe.simulation.Difficulty;
import com.example.reframe.simulation.SimulationType;
import com.example.reframe.simulation.exceptions.GenerationException;
import com.example.reframe.simulation.exceptions.SimulationNotActiveException;
import com.example.reframe.simulation.exceptions.SimulationNotEditableException;
import com.example.reframe.simulation.exceptions.SimulationNotFoundException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Map<String, String>> invalidFields(MethodArgumentNotValidException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        e.getFieldErrors().forEach(f -> errors.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return Map.of("errors", errors);
    }

    @ExceptionHandler(SimulationNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Map<String, String>> simulationNotFound(SimulationNotFoundException e) {
        return Map.of("errors", Map.of("id", e.getMessage()));
    }

    @ExceptionHandler(SimulationNotEditableException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Map<String, String>> simulationNotEditable(SimulationNotEditableException e) {
        return Map.of("errors", Map.of("status", e.getMessage()));
    }

    @ExceptionHandler(GenerationException.class)
    public ResponseEntity<Map<String, Map<String, String>>> generationFailed(GenerationException e) {
        ResponseEntity.BodyBuilder response = ResponseEntity.status(e.getStatus());
        if (e.getRetryAfterSeconds() != null) {
            response.header("Retry-After", String.valueOf(e.getRetryAfterSeconds()));
        }
        return response.body(Map.of("errors", Map.of("generate", e.getMessage())));
    }

    @ExceptionHandler(SimulationNotActiveException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Map<String, String>> simulationNotActive(SimulationNotActiveException e) {
        return Map.of("errors", Map.of("status", e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Map<String, String>> badParameter(MethodArgumentTypeMismatchException e) {
        return Map.of("errors", Map.of(e.getName(), "must be a valid UUID"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Map<String, String>> unreadableBody(HttpMessageNotReadableException e) {
        return Map.of("errors", Map.of("body",
                "Send valid JSON. type is one of " + Arrays.toString(SimulationType.values())
                        + " and difficulty is one of "
                        + Arrays.toString(Difficulty.values()) + "."));
    }
}
