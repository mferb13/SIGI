
package com.intek.sigi.services.usuarios;

import com.intek.sigi.entities.Colaborador;
import com.intek.sigi.repositories.ColaboradorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ColaboradorService {

    private final ColaboradorRepository colaboradorRepository;

    public ColaboradorService(ColaboradorRepository colaboradorRepository) {
        this.colaboradorRepository = colaboradorRepository;
    }

    @Transactional(readOnly = true)
    public List<Colaborador> listarTodos() {
        return colaboradorRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Colaborador> buscarPorDocumento(String documento) {
        return colaboradorRepository.findByDocumento(documento);
    }

    @Transactional(readOnly = true)
    public Optional<Colaborador> buscarPorId(Integer id) {
        return colaboradorRepository.findById(id);
    }

    public Colaborador guardar(Colaborador colaborador) {
        return colaboradorRepository.save(colaborador);
    }

    public Colaborador actualizar(Colaborador colaborador) {
        return colaboradorRepository.save(colaborador);
    }
}
