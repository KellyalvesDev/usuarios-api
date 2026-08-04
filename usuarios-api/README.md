# Cadastro, Login e Sessão Temporária - Spring Boot

Projeto de prática de back-end: cadastro de usuário persistido em banco de
dados (H2, em memória), login que gera um **token de sessão válido por
1 minuto**, e uma API protegida que só responde enquanto essa sessão
estiver ativa.

## Estrutura

```
usuarios-api/
├── pom.xml
└── src/main/java/com/estudos/usuariosapi/
    ├── UsuariosApiApplication.java     -> classe principal (main)
    ├── model/Usuario.java              -> entidade JPA (id, nome, email, senha)
    ├── repository/UsuarioRepository.java
    ├── dto/LoginRequest.java           -> corpo esperado no POST /login
    ├── dto/LoginResponse.java          -> retorno do login (token + mensagem)
    ├── service/SessaoService.java      -> controla os tokens ativos e a expiração
    └── controller/
        ├── UsuarioController.java      -> POST /usuarios (cadastro)
        ├── AuthController.java         -> POST /login
        └── AcessoController.java       -> GET /acesso-garantido (protegida)
```

## Como funciona o fluxo

1. **Cadastro** (`POST /usuarios`): salva nome, email e senha no banco H2.
2. **Login** (`POST /login`): confere email/senha contra o banco. Se
   baterem, gera um token (`UUID`) e guarda em memória, junto com o
   horário em que ele expira (agora + 60 segundos).
3. **Acesso garantido** (`GET /acesso-garantido`): o cliente manda o token
   recebido no login pelo header `Authorization`. Se o token existir e
   ainda não tiver passado 1 minuto, retorna `"Acesso garantido!"`. Caso
   contrário (token errado, ausente, ou expirado), retorna `401` com a
   mensagem `"Você não fez login..."`.

A "sessão" fica guardada em um `Map` em memória dentro do
`SessaoService` — não é um mecanismo de autenticação de produção (não usa
Spring Security, JWT, cookies, etc.), é uma implementação simples para
fixar o conceito de expiração de sessão.

## Pré-requisitos

- JDK 17+
- IntelliJ IDEA

Não precisa instalar MySQL nem nada parecido: o H2 roda em memória, junto
com a própria aplicação.

## Como rodar no IntelliJ

1. Abra a pasta `usuarios-api` no IntelliJ.
2. Aguarde o Maven baixar as dependências.
3. Rode `UsuariosApiApplication`.
4. A API sobe em `http://localhost:8080`.

## Testando o fluxo completo (PowerShell)

**1. Cadastrar um usuário:**
```powershell
Invoke-RestMethod -Uri http://localhost:8080/usuarios -Method Post -ContentType "application/json" -Body '{"nome": "Kelly Alves", "email": "kelly@email.com", "senha": "123456"}'
```

**2. Fazer login (guarde o token retornado):**
```powershell
$resposta = Invoke-RestMethod -Uri http://localhost:8080/login -Method Post -ContentType "application/json" -Body '{"email": "kelly@email.com", "senha": "123456"}'
$token = $resposta.token
$resposta
```

**3. Acessar a API protegida (dentro de 1 minuto após o login):**
```powershell
Invoke-RestMethod -Uri http://localhost:8080/acesso-garantido -Headers @{ Authorization = $token }
```
Deve retornar: `Acesso garantido!`

**4. Esperar mais de 1 minuto e tentar de novo:**
```powershell
Start-Sleep -Seconds 65
Invoke-RestMethod -Uri http://localhost:8080/acesso-garantido -Headers @{ Authorization = $token }
```
Agora deve dar erro `401` com a mensagem dizendo que o login não foi
feito (ou que a sessão expirou).

> Se preferir usar `curl.exe`, troque as aspas duplas escapadas por
> aspas simples por fora, como fizemos nos exercícios anteriores.

## Console do banco H2 (opcional)

Com a aplicação rodando, acesse `http://localhost:8080/h2-console` no
navegador. Use a JDBC URL `jdbc:h2:mem:usuariosdb`, usuário `sa` e senha
em branco, pra ver a tabela `USUARIO` sendo populada em tempo real.

## Como subir esse projeto para o GitHub

```bash
git init
git add .
git commit -m "Cadastro, login e sessao temporaria com Spring Boot"
git branch -M main
git remote add origin https://github.com/SEU_USUARIO/usuarios-api.git
git push -u origin main
```
