package com.servicehub.servicehub_api.service;

import com.servicehub.servicehub_api.dto.CreateReviewDto;
import com.servicehub.servicehub_api.dto.ReviewResponseDto;
import com.servicehub.servicehub_api.model.RequestStatus;
import com.servicehub.servicehub_api.model.Review;
import com.servicehub.servicehub_api.model.ServiceRequest;
import com.servicehub.servicehub_api.model.User;
import com.servicehub.servicehub_api.repository.ReviewRepository;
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
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ServiceRequestRepository requestRepository;
    private final ServiceOfferingRepository serviceRepository;
    private final UserRepository userRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         ServiceRequestRepository requestRepository,
                         ServiceOfferingRepository serviceRepository,
                         UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.requestRepository = requestRepository;
        this.serviceRepository = serviceRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ReviewResponseDto avaliar(Long requestId, CreateReviewDto dto, String userEmail) {
        User reviewer = userRepository.findByEmail(userEmail.trim().toLowerCase())
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado."));

        ServiceRequest req = requestRepository.findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("Ordem de serviço não encontrada."));

        if (!req.getClient().getId().equals(reviewer.getId())) {
            throw new AccessDeniedException("Apenas o cliente que abriu a ordem pode avaliá-la.");
        }

        if (req.getStatus() != RequestStatus.COMPLETED) {
            throw new IllegalStateException("A ordem só pode ser avaliada após ser concluída.");
        }

        if (reviewRepository.existsByRequestId(requestId)) {
            throw new IllegalStateException("Esta ordem já foi avaliada.");
        }

        Review review = new Review();
        review.setRequest(req);
        review.setReviewer(reviewer);
        review.setRating(dto.rating());
        review.setComment(dto.comment() != null ? HtmlUtils.htmlEscape(dto.comment().trim()) : null);

        return ReviewResponseDto.from(reviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponseDto> listarPorServico(Long serviceId, Pageable pageable) {
        if (!serviceRepository.existsById(serviceId)) {
            throw new EntityNotFoundException("Serviço não encontrado.");
        }
        return reviewRepository.findByRequestServiceId(serviceId, pageable)
                .map(ReviewResponseDto::from);
    }
}