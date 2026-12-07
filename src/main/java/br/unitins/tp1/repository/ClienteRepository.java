package br.unitins.tp1.repository;

import br.unitins.tp1.model.Cliente;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ClienteRepository implements PanacheRepository<Cliente> {

    public Cliente findByUsuarioId(Long usuarioId) {
        if (usuarioId == null) {
            return null;
        }
        return find("usuario.id = ?1", usuarioId).firstResult();
    }

    public Cliente findByCpf(String cpf) {
        if (cpf == null) {
            return null;
        }
        return find("cpf = ?1", cpf).firstResult();
    }
}
