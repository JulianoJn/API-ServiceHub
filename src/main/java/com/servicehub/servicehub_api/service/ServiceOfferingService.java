package com.servicehub.servicehub_api.service;

import com.servicehub.servicehub_api.dto.ServiceRequestDto;
import com.servicehub.servicehub_api.dto.ServiceResponseDto;
import com.servicehub.servicehub_api.model.ServiceOffering;
import com.servicehub.servicehub_api.model.User;
import com.servicehub.servicehub_api.repository.ServiceOfferingRepository;
import com.servicehub.servicehub_api.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

@Service
public class ServiceOfferingService {

    private final ServiceOfferingRepository serviceRepository;
    private final UserRepository userRepository;

    public ServiceOfferingService(ServiceOfferingRepository serviceRepository,
                                  UserRepository userRepository) {
        this.serviceRepository = serviceRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ServiceResponseDto criar(ServiceRequestDto dto, String userEmail) {
        User provider = userRepository.findByEmail(userEmail.trim().toLowerCase())
                .orElseThrow(() -> new EntityNotFoundException("Usuário autenticado não encontrado."));

        ServiceOffering entity = new ServiceOffering();
        entity.setTitle(HtmlUtils.htmlEscape(dto.title().trim()));
        entity.setDescription(dto.description() != null ? HtmlUtils.htmlEscape(dto.description().trim()) : null);
        entity.setPrice(dto.price());
        entity.setCategory(dto.category());
        entity.setProvider(provider);
        entity.setIsActive(true);

        ServiceOffering saved = serviceRepository.save(entity);
        return ServiceResponseDto.from(saved);
    }

    @Transactional(readOnly = true)
    public Page<ServiceResponseDto> listarAtivos(Pageable pageable) {
        return serviceRepository.findByIsActiveTrue(pageable)
                .map(ServiceResponseDto::from);
    }

    @Transactional(readOnly = true)
    public ServiceResponseDto buscarPorId(Long id) {
        ServiceOffering service = serviceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Serviço não encontrado."));

        if (Boolean.FALSE.equals(service.getIsActive())) {
            throw new EntityNotFoundException("Serviço não encontrado.");
        }

        return ServiceResponseDto.from(service);
    }
}