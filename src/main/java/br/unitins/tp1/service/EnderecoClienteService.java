package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.EnderecoClienteDTO;
import br.unitins.tp1.model.EnderecoCliente;

public interface EnderecoClienteService {

    List<EnderecoCliente> listarPorUsuario(Long usuarioId);

    EnderecoCliente buscarPorId(Long id);

    EnderecoCliente criar(Long usuarioId, EnderecoClienteDTO dto);

    void atualizar(Long id, EnderecoClienteDTO dto);

    void excluir(Long id);
}
