package com.adoptapet.service.impl;

import com.adoptapet.dto.response.RefugioResponse;
import com.adoptapet.exception.ResourceNotFoundException;
import com.adoptapet.repository.RefugioRepository;
import com.adoptapet.service.RefugioService;
import com.adoptapet.util.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefugioServiceImpl implements RefugioService {

    private final RefugioRepository refugioRepository;

    public RefugioServiceImpl(RefugioRepository refugioRepository) {
        this.refugioRepository = refugioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public RefugioResponse obtener() {
        return refugioRepository.findFirstByOrderByIdAsc()
                .map(DtoMapper::toRefugio)
                .orElseThrow(() -> new ResourceNotFoundException("No hay un refugio registrado"));
    }
}
