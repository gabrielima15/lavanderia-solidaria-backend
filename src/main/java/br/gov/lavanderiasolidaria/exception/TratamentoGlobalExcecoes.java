package br.gov.lavanderiasolidaria.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class TratamentoGlobalExcecoes {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<RespostaErro> tratarStatus(ResponseStatusException ex, WebRequest request) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        String mensagem = ex.getReason() == null ? mensagemPadrao(status) : ex.getReason();
        return resposta(status, mensagem, request, Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RespostaErro> tratarValidacao(MethodArgumentNotValidException ex, WebRequest request) {
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(erro ->
            campos.putIfAbsent(erro.getField(), erro.getDefaultMessage() == null
                ? "Valor inválido." : erro.getDefaultMessage())
        );
        return resposta(HttpStatus.BAD_REQUEST, "Um ou mais campos possuem dados inválidos.", request, campos);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RespostaErro> tratarCorpoInvalido(HttpMessageNotReadableException ex, WebRequest request) {
        return resposta(HttpStatus.BAD_REQUEST,
            "O corpo da requisição está inválido ou possui um formato de data/hora incorreto.", request, Map.of());
    }

    @ExceptionHandler({ConstraintViolationException.class, MissingServletRequestParameterException.class,
        MethodArgumentTypeMismatchException.class})
    public ResponseEntity<RespostaErro> tratarParametroInvalido(Exception ex, WebRequest request) {
        return resposta(HttpStatus.BAD_REQUEST,
            "Um parâmetro obrigatório está ausente ou possui um valor inválido.", request, Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<RespostaErro> tratarIntegridade(DataIntegrityViolationException ex, WebRequest request) {
        return resposta(HttpStatus.CONFLICT,
            "Não foi possível concluir a operação porque os dados entram em conflito com um registro existente.",
            request, Map.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<RespostaErro> tratarRotaNaoEncontrada(NoResourceFoundException ex, WebRequest request) {
        return resposta(HttpStatus.NOT_FOUND, "A rota solicitada não foi encontrada.", request, Map.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<RespostaErro> tratarMetodoNaoPermitido(
        HttpRequestMethodNotSupportedException ex, WebRequest request
    ) {
        return resposta(HttpStatus.METHOD_NOT_ALLOWED,
            "O método HTTP utilizado não é permitido para esta rota.", request, Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<RespostaErro> tratarErroInterno(Exception ex, WebRequest request) {
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR,
            "Ocorreu um erro inesperado. Tente novamente mais tarde.", request, Map.of());
    }

    private ResponseEntity<RespostaErro> resposta(
        HttpStatus status, String mensagem, WebRequest request, Map<String, String> campos
    ) {
        String caminho = request instanceof ServletWebRequest servlet
            ? servlet.getRequest().getRequestURI() : "";
        return ResponseEntity.status(status).body(new RespostaErro(
            LocalDateTime.now(), status.value(), descricaoStatus(status), mensagem, caminho, campos
        ));
    }

    private String descricaoStatus(HttpStatus status) {
        return switch (status) {
            case BAD_REQUEST -> "Requisição inválida";
            case UNAUTHORIZED -> "Não autorizado";
            case FORBIDDEN -> "Acesso negado";
            case NOT_FOUND -> "Não encontrado";
            case METHOD_NOT_ALLOWED -> "Método não permitido";
            case CONFLICT -> "Conflito";
            case INTERNAL_SERVER_ERROR -> "Erro interno";
            default -> "Erro na requisição";
        };
    }

    private String mensagemPadrao(HttpStatus status) {
        return switch (status) {
            case BAD_REQUEST -> "A requisição possui dados inválidos.";
            case NOT_FOUND -> "O recurso solicitado não foi encontrado.";
            case CONFLICT -> "A operação não pode ser concluída devido a um conflito.";
            default -> "Não foi possível concluir a requisição.";
        };
    }
}
