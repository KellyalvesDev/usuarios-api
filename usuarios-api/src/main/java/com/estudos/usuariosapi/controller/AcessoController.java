package com.estudos.usuariosapi.controller;

import com.estudos.usuariosapi.service.SessaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/acesso-garantido")
public class AcessoController {

    private final SessaoService sessaoService;

    public AcessoController(SessaoService sessaoService) {
        this.sessaoService = sessaoService;
    }

    /**
     * GET /acesso-garantido
     * Só retorna a mensagem de sucesso se o token enviado no header
     * "Authorization" pertencer a uma sessão de login ainda válida
     * (dentro de 1 minuto após o login). Caso contrário, barra o acesso.
     */
    @GetMapping
    public ResponseEntity<String> acessoGarantido(
            @RequestHeader(value = "Authorization", required = false) String token) {

        if (sessaoService.sessaoValida(token)) {
            return ResponseEntity.ok("Acesso garantido!");
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body("Você não fez login, ou sua sessão expirou. Faça login novamente.");
    }
}
