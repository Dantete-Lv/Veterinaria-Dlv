
package com.patitas.mascota.application;

import com.patitas.mascota.domain.exception.MascotaNotFoundException;
import com.patitas.mascota.domain.exception.DuenioNoEncontradoException;
import com.patitas.mascota.domain.model.Mascota;
import com.patitas.mascota.domain.port.in.MascotaService;
import com.patitas.mascota.domain.port.out.MascotaRepositoryPort;
import com.patitas.mascota.domain.port.out.DuenioServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MascotaServiceImpl implements MascotaService {

    private final MascotaRepositoryPort mascotaRepository;
    private final DuenioServicePort duenioService;

    @Override
    public List<Mascota> listarTodos() {
        return mascotaRepository.buscarTodos();
    }

    @Override
    public Mascota buscarPorId(Long id) {
        Mascota mascota = mascotaRepository.buscarPorId(id);
        if (mascota == null) {
            throw new MascotaNotFoundException(id);
        }
        return mascota;
    }

    @Override
    public List<Mascota> buscarPorDuenioId(Long duenioId) {
        return mascotaRepository.buscarPorDuenioId(duenioId);
    }

    private void validarDuenio(Long duenioId) {
        if (!duenioService.existePorId(duenioId)) {
            throw new DuenioNoEncontradoException(duenioId);
        }
    }

    @Override
    @Transactional
    public Mascota registrar(Mascota mascota) {
        validarDuenio(mascota.getDuenioId());
        return mascotaRepository.guardar(mascota);
    }

    @Override
    @Transactional
    public Mascota actualizar(Long id, Mascota mascota) {
        Mascota existente = buscarPorId(id);

        validarDuenio(mascota.getDuenioId());

        existente.setNombre(mascota.getNombre());
        existente.setEspecie(mascota.getEspecie());
        existente.setRaza(mascota.getRaza());
        existente.setFechaNacimiento(mascota.getFechaNacimiento());
        existente.setDuenioId(mascota.getDuenioId());

        return mascotaRepository.guardar(existente);
    }

    @Override
    @Transactional
    public void eliminarPorId(Long id) {
        buscarPorId(id);
        mascotaRepository.eliminarPorId(id);
    }
}
