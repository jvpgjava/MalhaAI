package br.edu.malhaai.infrastructure.adapter.in.web;

import br.edu.malhaai.domain.exception.AcessoNegadoException;
import br.edu.malhaai.domain.exception.CredenciaisInvalidasException;
import br.edu.malhaai.domain.exception.DisciplinaNaoEncontradaException;
import br.edu.malhaai.domain.exception.DomainException;
import br.edu.malhaai.domain.exception.EmailJaCadastradoException;
import br.edu.malhaai.domain.exception.GrafoCiclicoException;
import br.edu.malhaai.domain.exception.LlmIndisponivelException;
import br.edu.malhaai.domain.exception.PreRequisitoInvalidoException;
import br.edu.malhaai.domain.exception.SemestreInvalidoException;
import br.edu.malhaai.domain.exception.UsuarioNaoEncontradoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DomainException.class)
    public ProblemDetail handleDomain(DomainException ex) {
        return switch (ex) {
            case DisciplinaNaoEncontradaException _, UsuarioNaoEncontradoException _ ->
                    problem(HttpStatus.NOT_FOUND, "Recurso não encontrado");
            case EmailJaCadastradoException _ ->
                    problem(HttpStatus.CONFLICT, "Não foi possível concluir o cadastro com estes dados");
            case AcessoNegadoException _ ->
                    problem(HttpStatus.FORBIDDEN, "Acesso negado");
            case CredenciaisInvalidasException _ ->
                    problem(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
            case LlmIndisponivelException _ ->
                    problem(HttpStatus.SERVICE_UNAVAILABLE, "Serviço de IA temporariamente indisponível");
            case GrafoCiclicoException _, PreRequisitoInvalidoException _, SemestreInvalidoException _ ->
                    problem(HttpStatus.BAD_REQUEST, safeMessage(ex.getMessage()));
        };
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex) {
        return problem(HttpStatus.FORBIDDEN, "Acesso negado");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
        return problem(HttpStatus.BAD_REQUEST, safeMessage(ex.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Violação de integridade de dados: {}", ex.getMostSpecificCause().getMessage());
        return problem(HttpStatus.CONFLICT, "Operação conflita com dados existentes");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldError();
        String message = fieldError != null && fieldError.getDefaultMessage() != null
                ? fieldError.getDefaultMessage()
                : "Dados inválidos";
        return problem(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Erro inesperado no processamento da requisição", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Não foi possível concluir a solicitação no momento. Tente novamente em instantes.");
    }

    private static ProblemDetail problem(HttpStatus status, String message) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(status, message);
        detail.setProperty("message", message);
        return detail;
    }

    private static String safeMessage(String raw) {
        if (raw == null || raw.isBlank() || raw.length() > 200) {
            return "Requisição inválida";
        }
        return raw;
    }
}
