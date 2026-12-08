package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.model.Mouse;

public interface ListaDesejoService {

    List<Mouse> listar(Long usuarioId);

    Mouse adicionar(Long usuarioId, Long mouseId);

    void remover(Long usuarioId, Long mouseId);
}
