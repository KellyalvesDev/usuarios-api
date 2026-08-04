package com.estudos.usuariosapi.controller;

import com.estudos.usuariosapi.model.Usuario;
import com.estudos.usuariosapi.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * POST /usuarios
     * Cadastra um novo usuário (nome, email e senha) e salva no banco H2.
     */
    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Usuario usuario) {

        if (usuario.getNome() == null || usuario.getEmail() == null || usuario.getSenha() == null) {
            return ResponseEntity.badRequest().body("Os campos nome, email e senha são obrigatórios.");
        }

        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Já existe um usuário cadastrado com este email.");
        }

        Usuario salvo = usuarioRepository.save(usuario);

        // Não devolve a senha na resposta, por boa prática.
        salvo.setSenha(null);

        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }
}
