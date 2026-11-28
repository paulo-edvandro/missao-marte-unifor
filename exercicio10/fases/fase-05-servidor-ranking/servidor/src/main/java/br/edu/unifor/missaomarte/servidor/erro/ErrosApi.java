package br.edu.unifor.missaomarte.servidor.erro;

import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import java.util.TreeMap;

@RestControllerAdvice
public class ErrosApi extends ResponseEntityExceptionHandler {
    public static ProblemDetail problema(HttpStatusCode status, String detalhe) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setTitle(HttpStatus.valueOf(status.value()).getReasonPhrase());
        return problema;
    }
    @ExceptionHandler(ApiException.class)
    ResponseEntity<ProblemDetail> negocio(ApiException e) {
        return ResponseEntity.status(e.getStatus()).body(problema(e.getStatus(), e.getMessage()));
    }
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        var problema = problema(status, "Campos invalidos.");
        var campos = new TreeMap<String, String>();
        e.getBindingResult().getFieldErrors().forEach(erro ->
                campos.putIfAbsent(erro.getField(), erro.getDefaultMessage()));
        problema.setProperty("campos", campos);
        return ResponseEntity.status(status).body(problema);
    }
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception e, Object body,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return new ResponseEntity<>(problema(status, status.value() == 400
                ? "Requisicao invalida." : "Nao foi possivel atender a requisicao."), headers, status);
    }
    @ExceptionHandler(Exception.class)
    ResponseEntity<ProblemDetail> inesperado(Exception e) {
        return ResponseEntity.status(500).body(problema(HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno. Tente novamente."));
    }
}
