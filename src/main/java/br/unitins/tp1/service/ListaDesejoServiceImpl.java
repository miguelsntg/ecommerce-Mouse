package br.unitins.tp1.service;

import java.util.Comparator;
import java.util.List;

import br.unitins.tp1.exception.EntityNotFoundException;
import br.unitins.tp1.exception.ValidationException;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.ListaDesejo;
import br.unitins.tp1.model.Mouse;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.ListaDesejoRepository;
import br.unitins.tp1.repository.MouseRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class ListaDesejoServiceImpl implements ListaDesejoService {

    @Inject
    ListaDesejoRepository repository;

    @Inject
    ClienteRepository clienteRepository;

    @Inject
    MouseRepository mouseRepository;

    @Override
    @Transactional
    public List<Mouse> listar(Long usuarioId) {
        ListaDesejo lista = repository.findByUsuarioId(usuarioId);
        if (lista == null) {
            return List.of();
        }
        return lista.getMouses().stream()
                .sorted(Comparator.comparing(Mouse::getId))
                .toList();
    }

    @Override
    @Transactional
    public Mouse adicionar(Long usuarioId, Long mouseId) {
        Mouse mouse = buscarMouse(mouseId);
        ListaDesejo lista = repository.findByUsuarioId(usuarioId);

        if (lista == null) {
            Cliente cliente = clienteRepository.findByUsuarioId(usuarioId);
            if (cliente == null) {
                throw new EntityNotFoundException("Cliente não encontrado");
            }
            lista = new ListaDesejo();
            lista.setCliente(cliente);
            repository.persist(lista);
        }

        if (!lista.getMouses().add(mouse)) {
            throw new ValidationException("mouseId", "Produto já está na lista de desejos");
        }
        return mouse;
    }

    @Override
    @Transactional
    public void remover(Long usuarioId, Long mouseId) {
        Mouse mouse = buscarMouse(mouseId);
        ListaDesejo lista = repository.findByUsuarioId(usuarioId);

        if (lista == null || !lista.getMouses().remove(mouse)) {
            throw new EntityNotFoundException("Produto não está na lista de desejos");
        }
    }

    private Mouse buscarMouse(Long mouseId) {
        Mouse mouse = mouseRepository.findAtivoById(mouseId);
        if (mouse == null) {
            throw new EntityNotFoundException("Produto não encontrado");
        }
        return mouse;
    }
}
