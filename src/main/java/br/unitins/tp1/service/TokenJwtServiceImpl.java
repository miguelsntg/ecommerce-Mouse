package br.unitins.tp1.service;

import java.time.Duration;
import java.util.Set;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import br.unitins.tp1.model.Usuario;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TokenJwtServiceImpl implements TokenJwtService {

    @ConfigProperty(name = "mp.jwt.verify.issuer")
    String issuer;

    @Override
    public String gerarToken(Usuario usuario) {
        return Jwt.issuer(issuer)
                .subject(String.valueOf(usuario.getId()))
                .groups(Set.of(usuario.getPerfil().name()))
                .expiresIn(Duration.ofHours(1))
                .sign();
    }
}
