package com.servicehub.servicehub_api.repository;

import com.servicehub.servicehub_api.model.ServiceRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

    @Query("""
            SELECT sr FROM ServiceRequest sr
            WHERE sr.client.id = :userId OR sr.service.provider.id = :userId
            """)
    Page<ServiceRequest> findAllByParticipant(@Param("userId") Long userId, Pageable pageable);
}