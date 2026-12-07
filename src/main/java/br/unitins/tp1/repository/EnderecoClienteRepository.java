package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.EnderecoCliente;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EnderecoClienteRepository implements PanacheRepository<EnderecoCliente> {

    public List<EnderecoCliente> findByClienteUsuarioId(Long usuarioId) {
        return find("cliente.usuario.id = ?1", usuarioId).list();
    }
}
