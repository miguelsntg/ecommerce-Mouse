package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.exception.ConflitoException;
import br.unitins.tp1.exception.EntityNotFoundException;
import br.unitins.tp1.model.Marca;
import br.unitins.tp1.repository.MarcaRepository;
import br.unitins.tp1.repository.MouseRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class MarcaServiceImpl implements MarcaService {

    private static final String MSG_EM_USO = "A marca possui mouses vinculados e não pode ser excluída";

    @Inject
    MarcaRepository repository;

    @Inject
    MouseRepository mouseRepository;

    @Override
    @Transactional
    public Marca create(Marca marca) {
        repository.persist(marca);
        return marca;
    }

    @Override
    @Transactional
    public void update(Long id, Marca marca) {
        Marca marcaBanco = repository.findById(id);
        if (marcaBanco == null) {
            throw new EntityNotFoundException("Marca não encontrada");
        }
        marcaBanco.setNome(marca.getNome());
        marcaBanco.setPaisOrigem(marca.getPaisOrigem());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (mouseRepository.countByMarcaId(id) > 0) {
            throw new ConflitoException(MSG_EM_USO);
        }
        repository.deleteById(id);
        try {
            // Força o DELETE aqui: se um mouse foi vinculado entre a contagem e a exclusão,
            // a chave estrangeira recusa e a resposta é 409 em vez de erro 500
            repository.flush();
        } catch (PersistenceException e) {
            if (ConflitoException.causadaPorViolacaoDeIntegridade(e)) {
                throw new ConflitoException(MSG_EM_USO);
            }
            throw e;
        }
    }

    @Override
    public Marca findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<Marca> findByNome(String nome) {
        return repository.findByNome(nome);
    }

    @Override
    public List<Marca> findAll() {
        return repository.listAll();
    }
}
