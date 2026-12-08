package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.exception.ConflitoException;
import br.unitins.tp1.exception.EntityNotFoundException;
import br.unitins.tp1.model.Fornecedor;
import br.unitins.tp1.repository.FornecedorRepository;
import br.unitins.tp1.repository.MouseRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class FornecedorServiceImpl implements FornecedorService {

    private static final String MSG_EM_USO = "O fornecedor possui mouses vinculados e não pode ser excluído";

    @Inject
    FornecedorRepository repository;

    @Inject
    MouseRepository mouseRepository;

    @Override
    @Transactional
    public Fornecedor create(Fornecedor fornecedor) {
        repository.persist(fornecedor);
        return fornecedor;
    }

    @Override
    @Transactional
    public void update(Long id, Fornecedor fornecedor) {
        Fornecedor fornecedorBanco = repository.findById(id);
        if (fornecedorBanco == null) {
            throw new EntityNotFoundException("Fornecedor não encontrado");
        }
        fornecedorBanco.setNome(fornecedor.getNome());
        fornecedorBanco.setCnpj(fornecedor.getCnpj());
        fornecedorBanco.setTelefone(fornecedor.getTelefone());
        fornecedorBanco.setEmail(fornecedor.getEmail());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (mouseRepository.countByFornecedorId(id) > 0) {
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
    public Fornecedor findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<Fornecedor> findByNome(String nome) {
        return repository.findByNome(nome);
    }

    @Override
    public List<Fornecedor> findAll() {
        return repository.listAll();
    }
}
