package com.patitas.mascota.adapter.out.feign;

import com.patitas.mascota.domain.port.out.DuenioServicePort;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DuenioFeignAdapter implements DuenioServicePort {

    private final DuenioFeignClient duenioFeignClient;

    @Override
    public boolean existePorId(Long duenioId) {
        try {
            duenioFeignClient.buscarPorId(duenioId);
            return true;
        } catch (FeignException.NotFound ex) {
            return false;
        }
    }
}