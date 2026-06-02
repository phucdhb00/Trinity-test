package trinity.oppe_be.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.core.MethodParameter;
import trinity.oppe_be.dto.request.CreateProductRequest;

import java.lang.reflect.Method;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleValidationErrors_returnsBadRequestWithFieldErrors() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/v1/products");

        MethodArgumentNotValidException exception = validationException();

        ResponseEntity<ErrorResponse> response = handler.handleValidationErrors(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getError()).isEqualTo("Validation Failed");
        assertThat(response.getBody().getFieldErrors())
                .containsEntry("sku", "sku is required")
                .containsEntry("price", "price is required");
    }

    @Test
    void handleProductNotFound_returnsNotFound() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/v1/products/10");

        ResponseEntity<ErrorResponse> response = handler.handleProductNotFound(
                new ProductNotFoundException("id=10"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Product not found with sku: id=10");
        assertThat(response.getBody().getPath()).isEqualTo("/api/v1/products/10");
    }

    @Test
    void handleGeneral_returnsInternalServerError() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/v1/orders");

        ResponseEntity<ErrorResponse> response = handler.handleGeneral(
                new RuntimeException("boom"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("An unexpected error occurred");
    }

    private MethodArgumentNotValidException validationException() throws Exception {
        Method method = getClass().getDeclaredMethod("dummyEndpoint", CreateProductRequest.class);
        MethodParameter methodParameter = new MethodParameter(method, 0);
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(
                new CreateProductRequest(),
                "createProductRequest"
        );
        bindingResult.addError(new FieldError("createProductRequest", "sku", "sku is required"));
        bindingResult.addError(new FieldError("createProductRequest", "price", "price is required"));
        return new MethodArgumentNotValidException(methodParameter, bindingResult);
    }

    @SuppressWarnings("unused")
    private void dummyEndpoint(CreateProductRequest request) {
    }
}
