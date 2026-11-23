package kg.addtech.brokersclient.advice;

import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.NonUniqueResultException;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@ControllerAdvice
public class ExceptionAdvice {
    private static final Logger LOGGER = LoggerFactory.getLogger(ExceptionAdvice.class);

    @ExceptionHandler(value = {ConstraintViolationException.class})
    public void pSQLException(RuntimeException e, HttpServletResponse response) throws IOException {
        LOGGER.error(e.getMessage(), e);
        response.sendError(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Невозможно выполнить действие. Выполнение приведёт к нарушению целостности базы данных"
        );
    }

    @ExceptionHandler(value = {NonUniqueResultException.class})
    public void nonUniqueResultException(RuntimeException e, HttpServletResponse response) throws IOException {
        LOGGER.error(e.getMessage(), e);
        response.sendError(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Нарушение уникальности возвращаемой записи"
        );
    }

    /**
     * Translates {@link EntityNotFoundException} (thrown by *Service.findById /
     * findByUid when the entity is missing) into a 404 response instead of the
     * default 500. Applies to the entire controller surface.
     */
    @ExceptionHandler(value = {EntityNotFoundException.class})
    public void entityNotFound(EntityNotFoundException e, HttpServletResponse response) throws IOException {
        LOGGER.warn("Entity not found: {}", e.getMessage());
        response.sendError(HttpStatus.NOT_FOUND.value(), e.getMessage());
    }

    @ExceptionHandler(value = {AccessDeniedException.class})
    public void accessDenied(AccessDeniedException e, HttpServletResponse response) throws IOException {
        LOGGER.warn("Access denied: {}", e.getMessage());
        response.sendError(HttpStatus.FORBIDDEN.value(), e.getMessage());
    }

}
