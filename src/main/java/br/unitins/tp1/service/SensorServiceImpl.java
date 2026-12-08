package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.exception.ConflitoException;
import br.unitins.tp1.exception.EntityNotFoundException;
import br.unitins.tp1.model.Sensor;
import br.unitins.tp1.repository.MouseRepository;
import br.unitins.tp1.repository.SensorRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class SensorServiceImpl implements SensorService {

    private static final String MSG_EM_USO = "O sensor possui mouses vinculados e não pode ser excluído";

    @Inject
    SensorRepository repository;

    @Inject
    MouseRepository mouseRepository;

    @Override
    @Transactional
    public Sensor create(Sensor sensor) {
        repository.persist(sensor);
        return sensor;
    }

    @Override
    @Transactional
    public void update(Long id, Sensor sensor) {
        Sensor sensorBanco = repository.findById(id);
        if (sensorBanco == null) {
            throw new EntityNotFoundException("Sensor não encontrado");
        }
        sensorBanco.setNome(sensor.getNome());
        sensorBanco.setFabricante(sensor.getFabricante());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (mouseRepository.countBySensorId(id) > 0) {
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
    public Sensor findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<Sensor> findByNome(String nome) {
        return repository.findByNome(nome);
    }

    @Override
    public List<Sensor> findAll() {
        return repository.listAll();
    }
}
