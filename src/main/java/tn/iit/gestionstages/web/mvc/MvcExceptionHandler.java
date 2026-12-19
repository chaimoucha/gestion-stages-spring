package tn.iit.gestionstages.web.mvc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import jakarta.servlet.http.HttpServletRequest;
import tn.iit.gestionstages.exception.ResourceNotFoundException;

@ControllerAdvice(basePackages = "tn.iit.gestionstages.web.mvc")
public class MvcExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(MvcExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String introuvable(ResourceNotFoundException e, HttpServletRequest req) {
        log.warn("404 sur {} : {}", req.getRequestURI(), e.getMessage());
        return "error/404";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String erreur(Exception e, HttpServletRequest req) {
        log.error("Erreur sur {}", req.getRequestURI(), e);
        return "error/500";
    }
}