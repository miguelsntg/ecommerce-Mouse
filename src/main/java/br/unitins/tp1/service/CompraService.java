package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.CompraDTO;
import br.unitins.tp1.model.Compra;

public interface CompraService {

    Compra criar(Long usuarioId, CompraDTO dto);

    List<Compra> listarPorUsuario(Long usuarioId);

    Compra buscarPorId(Long id, Long usuarioId);
}
