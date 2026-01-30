package pl.booklovers.bookloverscommunity.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.ui.Model;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.booklovers.bookloverscommunity.dto.ApiErrorDto;

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalExceptionHandler {

    // ✅ 400
    @ExceptionHandler({
            IllegalArgumentException.class,
            IllegalStateException.class,
            ConstraintViolationException.class
    })
    public ResponseEntity<ApiErrorDto> handleBadRequest(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorDto(
                        400,
                        "Bad Request",
                        ex.getMessage(),
                        LocalDateTime.now()
                ));
    }

    // ✅ 403
    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ApiErrorDto> handleForbidden(SecurityException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiErrorDto(
                        403,
                        "Forbidden",
                        ex.getMessage(),
                        LocalDateTime.now()
                ));
    }

    // ✅ 404
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiErrorDto> handleNotFound(NotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiErrorDto(
                        404,
                        "Not Found",
                        ex.getMessage(),
                        LocalDateTime.now()
                ));
    }

    // ✅ walidacja @Valid
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDto> handleValidation(MethodArgumentNotValidException ex) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .findFirst()
                .orElse("Validation error");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorDto(
                        400,
                        "Validation Error",
                        message,
                        LocalDateTime.now()
                ));
    }

    // ✅ Thymeleaf
    @ExceptionHandler(BindException.class)
    public String handleFormValidation(
            BindException ex,
            Model model
    ) {
        model.addAttribute("errors", ex.getAllErrors());
        return "error/form-error";
    }

    // ✅ fallback → 500
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorDto> handleGeneric(Exception ex) {

        ex.printStackTrace(); // 🔥 DODAJ TO

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiErrorDto(
                        500,
                        "Internal Server Error",
                        ex.getMessage(), // 🔥 na czas debugowania
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public ResponseEntity<Void> handleNoResource() {
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(BusinessException.class)
    public String handleBusiness(
            BusinessException ex,
            RedirectAttributes redirectAttributes
    ) {

        redirectAttributes.addFlashAttribute(
                "errorMessage",
                ex.getMessage()
        );

        return "redirect:/admin/authors";
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<?> handleUsernameNotFound(UsernameNotFoundException ex) {
        throw ex; // pozwól Spring Security to obsłużyć
    }




}
