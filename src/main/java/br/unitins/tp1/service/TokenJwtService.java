package br.unitins.tp1.service;

import br.unitins.tp1.model.Usuario;

public interface TokenJwtService {

    String gerarToken(Usuario usuario);
}
