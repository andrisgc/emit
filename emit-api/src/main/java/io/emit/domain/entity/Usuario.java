package io.emit.domain.entity;

import io.emit.domain.exception.ValidacaoDominioException;
import io.emit.domain.valueobject.Email;
import java.time.LocalDateTime;
import java.util.UUID;

public class Usuario {
    private final UUID id;
    private String nome;
    private final Email email;
    private String senhaHash;
    private final LocalDateTime dataCadastro;
    private boolean ativo;
    private boolean emailConfirmado;
    private String tokenConfirmacao;
    private String tokenRecuperacao;
    private LocalDateTime tokenRecuperacaoExpira;
    private int tentativasLogin;
    private LocalDateTime bloqueadoAte;
    private LocalDateTime atualizadoEm;

    /**
     * Construtor completo usado para reconstruir um usuário já existente (ex.: vindo do banco via mapper).
     * Para cadastrar um novo usuário, utilize o factory method {@link #criarNovo(String, Email, String)}.
     */
    public Usuario(
            UUID id,
            String nome,
            Email email,
            String senhaHash,
            LocalDateTime dataCadastro,
            boolean ativo,
            boolean emailConfirmado,
            String tokenConfirmacao,
            String tokenRecuperacao,
            LocalDateTime tokenRecuperacaoExpira,
            int tentativasLogin,
            LocalDateTime bloqueadoAte,
            LocalDateTime atualizadoEm
    ) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
        this.dataCadastro = dataCadastro;
        this.ativo = ativo;
        this.emailConfirmado = emailConfirmado;
        this.tokenConfirmacao = tokenConfirmacao;
        this.tokenRecuperacao = tokenRecuperacao;
        this.tokenRecuperacaoExpira = tokenRecuperacaoExpira;
        this.tentativasLogin = tentativasLogin;
        this.bloqueadoAte = bloqueadoAte;
        this.atualizadoEm = atualizadoEm;
    }

    /**
     * Cria um novo usuário aplicando as invariantes de cadastro.
     * Nasce inativo e com e-mail não confirmado; só é ativado após confirmação via token (RF02).
     */
    public static Usuario criarNovo(String nome, Email email, String senhaHash) {
        String nomeLimpo = nome != null ? nome.trim() : "";
        if (nomeLimpo.length() < 2 || nomeLimpo.length() > 100) {
            throw new ValidacaoDominioException("O nome deve ter entre 2 e 100 caracteres.");
        }

        if (senhaHash == null || senhaHash.isBlank()) {
            throw new ValidacaoDominioException("O hash da senha não pode ser vazio.");
        }

        LocalDateTime now = LocalDateTime.now();
        String tokenConfirmacao = UUID.randomUUID().toString();

        return new Usuario(
                UUID.randomUUID(),
                nomeLimpo,
                email,
                senhaHash,
                now,
                false,
                false,
                tokenConfirmacao,
                null,
                null,
                0,
                null,
                now
        );
    }

    public void ativar() {
        this.ativo = true;
        this.emailConfirmado = true;
        this.tokenConfirmacao = null;
        this.atualizadoEm = LocalDateTime.now();
    }

    public void inativar() {
        this.ativo = false;
        this.atualizadoEm = LocalDateTime.now();
    }

    public void alterarSenha(String novaSenhaHash) {
        if (novaSenhaHash == null || novaSenhaHash.isBlank()) {
            throw new ValidacaoDominioException("O hash da nova senha não pode ser vazio.");
        }

        this.senhaHash = novaSenhaHash;
        this.tokenRecuperacao = null;
        this.tokenRecuperacaoExpira = null;
        this.atualizadoEm = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Email getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public boolean isEmailConfirmado() {
        return emailConfirmado;
    }

    public String getTokenConfirmacao() {
        return tokenConfirmacao;
    }

    public String getTokenRecuperacao() {
        return tokenRecuperacao;
    }

    public LocalDateTime getTokenRecuperacaoExpira() {
        return tokenRecuperacaoExpira;
    }

    public int getTentativasLogin() {
        return tentativasLogin;
    }

    public LocalDateTime getBloqueadoAte() {
        return bloqueadoAte;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }
}
