package br.unitins.tp1.repository;

import br.unitins.tp1.model.TokenRecuperacaoSenha;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TokenRecuperacaoSenhaRepository implements PanacheRepository<TokenRecuperacaoSenha> {

    public TokenRecuperacaoSenha findByToken(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        return find("token = ?1", token).firstResult();
    }
}
