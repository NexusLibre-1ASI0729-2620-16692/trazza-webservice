package com.trazza.trazzawebservice.shared;

import com.trazza.trazzawebservice.shared.interfaces.rest.GlobalExceptionHandler;
import com.trazza.trazzawebservice.shared.interfaces.rest.transform.ProblemDetailsAssembler;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler =
            new GlobalExceptionHandler(new ProblemDetailsAssembler(new StaticMessageSource()));

    @SuppressWarnings("unused")
    void endpoint(@RequestParam Double latitude, @PathVariable Long id) {
    }

    private MethodParameter parameter(int index) throws NoSuchMethodException {
        var method = getClass().getDeclaredMethod("endpoint", Double.class, Long.class);
        return new MethodParameter(method, index);
    }

    @Test
    void missingQueryParameterIsBadRequest() {
        var response = handler.handleMissingParameter(new MissingServletRequestParameterException("latitude", "Double"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void queryParameterWithWrongTypeIsBadRequest() throws NoSuchMethodException {
        var exception = new MethodArgumentTypeMismatchException("abc", Double.class, "latitude", parameter(0), null);

        assertEquals(HttpStatus.BAD_REQUEST, handler.handleTypeMismatch(exception).getStatusCode());
    }

    @Test
    void pathSegmentWithWrongTypeIsNotFound() throws NoSuchMethodException {
        var exception = new MethodArgumentTypeMismatchException("abc", Long.class, "id", parameter(1), null);

        assertEquals(HttpStatus.NOT_FOUND, handler.handleTypeMismatch(exception).getStatusCode());
    }
}
