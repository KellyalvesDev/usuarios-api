package com.estudos.usuariosapi.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessaoService {

    // Tempo que a sessão de login fica válida, conforme pedido no exercício.
    private static final long DURACAO_SESSAO_SEGUNDOS = 60;

    // Guarda o token gerado no login e o instante em que ele expira.
    // Em memória mesmo: some quando a aplicação reinicia.
    private final Map<String, LocalDateTime> sessoesAtivas = new ConcurrentHashMap<>();

    /**
     * Cria uma nova sessão (chamado no login) e devolve o token gerado.
     */
    public String criarSessao() {
        String token = UUID.randomUUID().toString();
        LocalDateTime expiraEm = LocalDateTime.now().plusSeconds(DURACAO_SESSAO_SEGUNDOS);
        sessoesAtivas.put(token, expiraEm);
        return token;
    }

    /**
     * Verifica se o token informado corresponde a uma sessão ainda válida.
     * Se já tiver expirado, remove da lista de sessões ativas.
     */
    public boolean sessaoValida(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }

        LocalDateTime expiraEm = sessoesAtivas.get(token);
        if (expiraEm == null) {
            return false;
        }

        if (LocalDateTime.now().isAfter(expiraEm)) {
            sessoesAtivas.remove(token);
            return false;
        }

        return true;
    }
}
