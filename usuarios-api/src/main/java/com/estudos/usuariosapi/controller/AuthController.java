package com.estudos.usuariosapi.controller;

import com.estudos.usuariosapi.dto.LoginRequest;
import com.estudos.usuariosapi.dto.LoginResponse;
import com.estudos.usuariosapi.model.Usuario;
import com.estudos.usuariosapi.repository.UsuarioRepository;
import com.estudos.usuariosapi.service.SessaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/login")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final SessaoService sessaoService;

    public AuthController(UsuarioRepository usuarioRepository, SessaoService sessaoService) {
        this.usuarioRepository = usuarioRepository;
        this.sessaoService = sessaoService;
    }

    /**
     * POST /login
     * Valida email e senha contra o banco. Se corresponderem a um usuário
     * cadastrado, gera um token de sessão válido por 1 minuto.
     */
    @PostMapping
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {

        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(loginRequest.getEmail());

        boolean credenciaisValidas = usuarioOpt.isPresent()
                && usuarioOpt.get().getSenha().equals(loginRequest.getSenha());

        if (!credenciaisValidas) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Email ou senha inválidos.");
        }

        String token = sessaoService.criarSessao();

        LoginResponse resposta = new LoginResponse(
                token,
                "Login realizado com sucesso! Use este token no header Authorization por até 1 minuto."
        );

        return ResponseEntity.ok(resposta);
    }
}
