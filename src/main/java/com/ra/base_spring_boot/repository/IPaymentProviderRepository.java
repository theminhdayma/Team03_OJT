package com.ra.base_spring_boot.repository;

import com.ra.base_spring_boot.model.PaymentProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IPaymentProviderRepository extends JpaRepository<PaymentProvider, Long> {

    @Query("SELECT p FROM PaymentProvider p WHERE p.status = 'ACTIVE'")
    List<PaymentProvider> findAllActive();

    @Query("SELECT p FROM PaymentProvider p WHERE p.status = 'ACTIVE'")
    Page<PaymentProvider> findAllActive(Pageable pageable);

    @Query("SELECT COUNT(p) FROM Payment p WHERE p.paymentProvider.id = :providerId")
    Long countPaymentsByProviderId(@Param("providerId") Long providerId);

    boolean existsByName(String name);
    boolean existsByCode(String code);

    @Query("SELECT p FROM PaymentProvider p WHERE p.id = :id AND p.status = 'ACTIVE'")
    PaymentProvider findById(long id);
}