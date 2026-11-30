package com.patitas.mascota.adapter.out.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-dueno")
public interface DuenioFeignClient {

    @GetMapping("/api/duenos/{id}")
    DuenioResponse buscarPorId(@PathVariable("id") Long id);
}