package com.servicehub.servicehub_api.service;

import com.servicehub.servicehub_api.dto.CreateServiceRequestDto;
import com.servicehub.servicehub_api.dto.ServiceRequestResponseDto;
import com.servicehub.servicehub_api.model.RequestStatus;
import com.servicehub.servicehub_api.model.ServiceOffering;
import com.servicehub.servicehub_api.model.ServiceRequest;
import com.servicehub.servicehub_api.model.User;
import com.servicehub.servicehub_api.repository.ServiceOfferingRepository;
import com.servicehub.servicehub_api.repository.ServiceRequestRepository;
import com.servicehub.servicehub_api.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

@Service
public class ServiceRequestService {

    private final ServiceRequestRepository requestRepository;
    private final ServiceOfferingRepository serviceRepository;
    private final UserRepository userRepository;

    public ServiceRequestService(ServiceRequestRepository requestRepository,
                                 ServiceOfferingRepository serviceRepository,
                                 UserRepository userRepository) {
        this.requestRepository = requestRepository;
        this.serviceRepository = serviceRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ServiceRequestResponseDto criar(CreateServiceRequestDto dto, String userEmail) {
        User client = buscarUsuario(userEmail);

        if ("ADMIN".equalsIgnoreCase(client.getRole())) {
            throw new AccessDeniedException("ADMIN não pode abrir ordens de serviço.");
        }

        ServiceOffering service = serviceRepository.findById(dto.serviceId())
                .orElseThrow(() -> new EntityNotFoundException("Serviço não encontrado."));

        if (Boolean.FALSE.equals(service.getIsActive())) {
            throw new IllegalStateException("Não é possível contratar um serviço inativo.");
        }

        if (service.getProvider().getId().equals(client.getId())) {
            throw new IllegalStateException("Você não pode contratar o próprio serviço.");
        }

        ServiceRequest req = new ServiceRequest();
        req.setService(service);
        req.setClient(client);
        req.setStatus(RequestStatus.PENDING);
        req.setScheduledAt(dto.scheduledAt());
        req.setNotes(dto.notes() != null ? HtmlUtils.htmlEscape(dto.notes().trim()) : null);
        req.setTotalPrice(service.getPrice()); // Preço congelado no momento da contratação

        return ServiceRequestResponseDto.from(requestRepository.save(req));
    }

    @Transactional(readOnly = true)
    public Page<ServiceRequestResponseDto> listar(String userEmail, Pageable pageable) {
        User user = buscarUsuario(userEmail);
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            return requestRepository.findAll(pageable).map(ServiceRequestResponseDto::from);
        }
        return requestRepository.findAllByParticipant(user.getId(), pageable)
                .map(ServiceRequestResponseDto::from);
    }

    @Transactional(readOnly = true)
    public ServiceRequestResponseDto buscarPorId(Long id, String userEmail) {
        User user = buscarUsuario(userEmail);
        ServiceRequest req = buscarOrdem(id);
        validarParticipanteOuAdmin(req, user);
        return ServiceRequestResponseDto.from(req);
    }

    @Transactional
    public ServiceRequestResponseDto atualizarStatus(Long id, RequestStatus novoStatus, String userEmail) {
        User user = buscarUsuario(userEmail);
        ServiceRequest req = buscarOrdem(id);

        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());
        boolean isClient = req.getClient().getId().equals(user.getId());
        boolean isProvider = req.getService().getProvider().getId().equals(user.getId());

        if (!isAdmin && !isClient && !isProvider) {
            throw new AccessDeniedException("Você não tem permissão para alterar esta ordem.");
        }

        RequestStatus atual = req.getStatus();
        boolean transicaoValida = switch (atual) {
            case PENDING -> (novoStatus == RequestStatus.ACCEPTED && (isProvider || isAdmin))
                    || (novoStatus == RequestStatus.CANCELLED);
            case ACCEPTED -> (novoStatus == RequestStatus.IN_PROGRESS && (isProvider || isAdmin))
                    || (novoStatus == RequestStatus.CANCELLED);
            case IN_PROGRESS -> (novoStatus == RequestStatus.COMPLETED && (isProvider || isAdmin));
            case COMPLETED, CANCELLED -> false;
        };

        if (!transicaoValida) {
            throw new IllegalStateException(
                    "Não é possível mudar de " + atual + " para " + novoStatus + ".");
        }

        req.setStatus(novoStatus);
        return ServiceRequestResponseDto.from(requestRepository.save(req));
    }

    private User buscarUsuario(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado."));
    }

    private ServiceRequest buscarOrdem(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Ordem de serviço não encontrada."));
    }

    private void validarParticipanteOuAdmin(ServiceRequest req, User user) {
        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());
        boolean isClient = req.getClient().getId().equals(user.getId());
        boolean isProvider = req.getService().getProvider().getId().equals(user.getId());

        if (!isAdmin && !isClient && !isProvider) {
            throw new AccessDeniedException("Você não tem acesso a esta ordem de serviço.");
        }
    }
}