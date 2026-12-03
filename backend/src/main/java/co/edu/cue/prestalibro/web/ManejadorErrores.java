package co.edu.cue.prestalibro.web;

import co.edu.cue.prestalibro.servicio.DatoInvalidoException;
import co.edu.cue.prestalibro.servicio.OperacionNoPermitidaException;
import co.edu.cue.prestalibro.servicio.RecursoNoEncontradoException;
import java.util.Comparator;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public RespuestaError noEncontrado(RecursoNoEncontradoException error) {
        return new RespuestaError(error.getMessage());
    }

    @ExceptionHandler(OperacionNoPermitidaException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public RespuestaError conflicto(OperacionNoPermitidaException error) {
        return new RespuestaError(error.getMessage());
    }

    @ExceptionHandler(DatoInvalidoException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RespuestaError datoInvalido(DatoInvalidoException error) {
        return new RespuestaError(error.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RespuestaError validacion(MethodArgumentNotValidException error) {
        String mensaje = error.getFieldErrors().stream()
                .sorted(Comparator.comparing(FieldError::getField))
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return new RespuestaError(mensaje);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RespuestaError cuerpoInvalido() {
        return new RespuestaError("El cuerpo de la petición no es válido");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RespuestaError tipoIncorrecto(MethodArgumentTypeMismatchException error) {
        return new RespuestaError("El valor de " + error.getName() + " no es válido");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public RespuestaError rutaInexistente() {
        return new RespuestaError("La ruta no existe");
    }
}
