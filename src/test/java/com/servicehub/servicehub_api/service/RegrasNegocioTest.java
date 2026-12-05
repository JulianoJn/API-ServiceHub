package com.servicehub.servicehub_api.service;

import com.servicehub.servicehub_api.dto.CreateReviewDto;
import com.servicehub.servicehub_api.dto.CreateServiceRequestDto;
import com.servicehub.servicehub_api.dto.ServiceRequestDto;
import com.servicehub.servicehub_api.model.RequestStatus;
import com.servicehub.servicehub_api.model.Review;
import com.servicehub.servicehub_api.model.ServiceOffering;
import com.servicehub.servicehub_api.model.ServiceRequest;
import com.servicehub.servicehub_api.model.User;
import com.servicehub.servicehub_api.repository.ReviewRepository;
import com.servicehub.servicehub_api.repository.ServiceOfferingRepository;
import com.servicehub.servicehub_api.repository.ServiceRequestRepository;
import com.servicehub.servicehub_api.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegrasNegocioTest {

    @Mock
    private ServiceRequestRepository requestRepository;
    @Mock
    private ServiceOfferingRepository serviceRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private ServiceRequestService serviceRequestService;
    @InjectMocks
    private ServiceOfferingService serviceOfferingService;
    @InjectMocks
    private ReviewService reviewService;

    private User provider;
    private User client;
    private User stranger;
    private User admin;
    private ServiceOffering activeService;
    private ServiceRequest order;

    @BeforeEach
    void setup() {
        provider = new User();
        provider.setId(1L);
        provider.setFullName("Maria Prestadora");
        provider.setEmail("prestador@email.com");
        provider.setRole("PROVIDER");

        client = new User();
        client.setId(2L);
        client.setFullName("Joao Cliente");
        client.setEmail("cliente@email.com");
        client.setRole("CLIENT");

        stranger = new User();
        stranger.setId(3L);
        stranger.setFullName("Outro Usuario");
        stranger.setEmail("outro@email.com");
        stranger.setRole("CLIENT");

        admin = new User();
        admin.setId(4L);
        admin.setFullName("Admin");
        admin.setEmail("admin@email.com");
        admin.setRole("ADMIN");

        activeService = new ServiceOffering();
        activeService.setId(10L);
        activeService.setTitle("Instalacao Eletrica");
        activeService.setPrice(new BigDecimal("150.00"));
        activeService.setProvider(provider);
        activeService.setIsActive(true);

        order = new ServiceRequest();
        order.setId(100L);
        order.setService(activeService);
        order.setClient(client);
        order.setStatus(RequestStatus.PENDING);
        order.setTotalPrice(new BigDecimal("150.00"));
    }

    @Test
    @DisplayName("RN04 - Prestador do servico e sempre o usuario autenticado que o criou")
    void rn04_prestadorSempreUsuarioAutenticado() {
        ServiceRequestDto dto = mock(ServiceRequestDto.class);
        when(dto.title()).thenReturn("Limpeza Residencial");
        when(dto.description()).thenReturn("Completa");
        when(dto.price()).thenReturn(new BigDecimal("120.00"));
        when(userRepository.findByEmail("prestador@email.com")).thenReturn(Optional.of(provider));
        when(serviceRepository.save(any(ServiceOffering.class))).thenAnswer(inv -> {
            ServiceOffering s = inv.getArgument(0);
            s.setId(11L);
            return s;
        });

        var response = serviceOfferingService.criar(dto, "prestador@email.com");

        assertEquals(provider.getId(), response.providerId());
    }

    @Test
    @DisplayName("RN06 - Ninguem pode contratar o proprio servico")
    void rn06_naoContrataProprioServico() {
        CreateServiceRequestDto dto = mock(CreateServiceRequestDto.class);
        when(dto.serviceId()).thenReturn(10L);
        when(userRepository.findByEmail("prestador@email.com")).thenReturn(Optional.of(provider));
        when(serviceRepository.findById(10L)).thenReturn(Optional.of(activeService));

        assertThrows(IllegalStateException.class,
                () -> serviceRequestService.criar(dto, "prestador@email.com"));
    }

    @Test
    @DisplayName("RN06 - Nao e possivel contratar um servico inativo")
    void rn06_naoContrataServicoInativo() {
        activeService.setIsActive(false);
        CreateServiceRequestDto dto = mock(CreateServiceRequestDto.class);
        when(dto.serviceId()).thenReturn(10L);
        when(userRepository.findByEmail("cliente@email.com")).thenReturn(Optional.of(client));
        when(serviceRepository.findById(10L)).thenReturn(Optional.of(activeService));

        assertThrows(IllegalStateException.class,
                () -> serviceRequestService.criar(dto, "cliente@email.com"));
    }

    @Test
    @DisplayName("RN06 - ADMIN nao pode abrir ordens de servico")
    void rn06_adminNaoAbreOrdem() {
        CreateServiceRequestDto dto = mock(CreateServiceRequestDto.class);
        when(userRepository.findByEmail("admin@email.com")).thenReturn(Optional.of(admin));

        assertThrows(AccessDeniedException.class,
                () -> serviceRequestService.criar(dto, "admin@email.com"));
    }

    @Test
    @DisplayName("RN07 - totalPrice da ordem congela o preco do servico na criacao")
    void rn07_congelaPrecoNaOrdem() {
        CreateServiceRequestDto dto = mock(CreateServiceRequestDto.class);
        when(dto.serviceId()).thenReturn(10L);
        when(userRepository.findByEmail("cliente@email.com")).thenReturn(Optional.of(client));
        when(serviceRepository.findById(10L)).thenReturn(Optional.of(activeService));
        when(requestRepository.save(any(ServiceRequest.class))).thenAnswer(inv -> {
            ServiceRequest saved = inv.getArgument(0);
            saved.setId(101L);
            return saved;
        });

        var response = serviceRequestService.criar(dto, "cliente@email.com");

        assertEquals(new BigDecimal("150.00"), response.totalPrice());
    }

    @Test
    @DisplayName("RN08 - Ordem concluida (COMPLETED) nao pode voltar para PENDING")
    void rn08_ordemConcluidaNaoVoltaParaPending() {
        order.setStatus(RequestStatus.COMPLETED);
        when(userRepository.findByEmail("prestador@email.com")).thenReturn(Optional.of(provider));
        when(requestRepository.findById(100L)).thenReturn(Optional.of(order));

        assertThrows(IllegalStateException.class,
                () -> serviceRequestService.atualizarStatus(100L, RequestStatus.PENDING, "prestador@email.com"));
    }

    @Test
    @DisplayName("RN08 - Prestador pode aceitar ordem PENDING (PENDING -> ACCEPTED)")
    void rn08_prestadorAceitaOrdem() {
        when(userRepository.findByEmail("prestador@email.com")).thenReturn(Optional.of(provider));
        when(requestRepository.findById(100L)).thenReturn(Optional.of(order));
        when(requestRepository.save(any(ServiceRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        var response = serviceRequestService.atualizarStatus(100L, RequestStatus.ACCEPTED, "prestador@email.com");

        assertEquals(RequestStatus.ACCEPTED, response.status());
    }

    @Test
    @DisplayName("RN09 - Apenas o cliente da ordem pode avalia-la")
    void rn09_apenasClienteAvalia() {
        order.setStatus(RequestStatus.COMPLETED);
        CreateReviewDto dto = mock(CreateReviewDto.class);
        when(userRepository.findByEmail("outro@email.com")).thenReturn(Optional.of(stranger));
        when(requestRepository.findById(100L)).thenReturn(Optional.of(order));

        assertThrows(AccessDeniedException.class,
                () -> reviewService.avaliar(100L, dto, "outro@email.com"));
    }

    @Test
    @DisplayName("RN09 - Ordem so pode ser avaliada apos COMPLETED")
    void rn09_soAvaliaAposConcluida() {
        order.setStatus(RequestStatus.IN_PROGRESS);
        CreateReviewDto dto = mock(CreateReviewDto.class);
        when(userRepository.findByEmail("cliente@email.com")).thenReturn(Optional.of(client));
        when(requestRepository.findById(100L)).thenReturn(Optional.of(order));

        assertThrows(IllegalStateException.class,
                () -> reviewService.avaliar(100L, dto, "cliente@email.com"));
    }

    @Test
    @DisplayName("RN09 - Ordem nao pode ser avaliada duas vezes")
    void rn09_naoAvaliaDuasVezes() {
        order.setStatus(RequestStatus.COMPLETED);
        CreateReviewDto dto = mock(CreateReviewDto.class);
        when(userRepository.findByEmail("cliente@email.com")).thenReturn(Optional.of(client));
        when(requestRepository.findById(100L)).thenReturn(Optional.of(order));
        when(reviewRepository.existsByRequestId(100L)).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> reviewService.avaliar(100L, dto, "cliente@email.com"));
    }

    @Test
    @DisplayName("RN12 - Servico inativo responde 404 ao publico")
    void rn12_servicoInativoRetorna404() {
        activeService.setIsActive(false);
        when(serviceRepository.findById(10L)).thenReturn(Optional.of(activeService));

        assertThrows(EntityNotFoundException.class,
                () -> serviceOfferingService.buscarPorId(10L));
    }

    @Test
    @DisplayName("RN13 - Usuario sem relacao com a ordem recebe 403")
    void rn13_terceiroNaoVeOrdem() {
        when(userRepository.findByEmail("outro@email.com")).thenReturn(Optional.of(stranger));
        when(requestRepository.findById(100L)).thenReturn(Optional.of(order));

        assertThrows(AccessDeniedException.class,
                () -> serviceRequestService.buscarPorId(100L, "outro@email.com"));
    }
}