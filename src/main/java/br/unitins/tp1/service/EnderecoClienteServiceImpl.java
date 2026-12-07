package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.EnderecoClienteDTO;
import br.unitins.tp1.exception.EntityNotFoundException;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.EnderecoCliente;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.EnderecoClienteRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class EnderecoClienteServiceImpl implements EnderecoClienteService {

    @Inject
    EnderecoClienteRepository repository;

    @Inject
    ClienteRepository clienteRepository;

    @Override
    public List<EnderecoCliente> listarPorUsuario(Long usuarioId) {
        return repository.findByClienteUsuarioId(usuarioId);
    }

    @Override
    public EnderecoCliente buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    @Transactional
    public EnderecoCliente criar(Long usuarioId, EnderecoClienteDTO dto) {
        Cliente cliente = clienteRepository.findByUsuarioId(usuarioId);
        if (cliente == null) {
            throw new EntityNotFoundException("Cliente não encontrado");
        }

        EnderecoCliente endereco = new EnderecoCliente();
        copiarCampos(endereco, dto);
        endereco.setCliente(cliente);
        repository.persist(endereco);
        return endereco;
    }

    @Override
    @Transactional
    public void atualizar(Long id, EnderecoClienteDTO dto) {
        EnderecoCliente endereco = repository.findById(id);
        if (endereco == null) {
            throw new EntityNotFoundException("Endereço não encontrado");
        }
        copiarCampos(endereco, dto);
    }

    @Override
    @Transactional
    public void excluir(Long id) {
        repository.deleteById(id);
    }

    private void copiarCampos(EnderecoCliente endereco, EnderecoClienteDTO dto) {
        endereco.setCep(dto.cep());
        endereco.setLogradouro(dto.logradouro().trim());
        endereco.setNumero(dto.numero().trim());
        endereco.setComplemento(dto.complemento() == null || dto.complemento().isBlank() ? null : dto.complemento().trim());
        endereco.setBairro(dto.bairro().trim());
        endereco.setCidade(dto.cidade().trim());
        endereco.setEstado(dto.estado().trim().toUpperCase());
    }
}
