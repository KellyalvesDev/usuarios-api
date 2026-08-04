package com.estudos.usuariosapi.dto;

public class LoginResponse {

    private String token;
    private String mensagem;

    public LoginResponse(String token, String mensagem) {
        this.token = token;
        this.mensagem = mensagem;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }
}
