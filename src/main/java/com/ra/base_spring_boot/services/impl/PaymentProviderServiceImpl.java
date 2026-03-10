package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.req.PaymentProviderRequestDTO;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.Pagination;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.PaymentProvider;
import com.ra.base_spring_boot.repository.IPaymentProviderRepository;
import com.ra.base_spring_boot.services.IPaymentProviderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentProviderServiceImpl implements IPaymentProviderService {

    private final IPaymentProviderRepository paymentProviderRepository;

    @Override
    public PagedResponse<PaymentProvider> getAllPaymentProviders(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PaymentProvider> providerPage = paymentProviderRepository.findAllActive(pageable);
        return new PagedResponse<>(
                providerPage.getContent(),
                new Pagination(
                        providerPage.getNumber(),
                        providerPage.getSize(),
                        providerPage.getTotalPages(),
                        providerPage.getTotalElements()
                )
        );
    }

    @Override
    public PaymentProvider createPaymentProvider(PaymentProviderRequestDTO requestDTO) {
        validateRequestDTO(requestDTO);
        if (paymentProviderRepository.existsByName(requestDTO.getName())) {
            throw new HttpBadRequest("Payment provider with name '" + requestDTO.getName() + "' already exists");
        }
        if (paymentProviderRepository.existsByCode(requestDTO.getCode())) {
            throw new HttpBadRequest("Payment provider with code '" + requestDTO.getCode() + "' already exists");
        }

        PaymentProvider provider = PaymentProvider.builder()
                .name(requestDTO.getName())
                .code(requestDTO.getCode())
                .status(com.ra.base_spring_boot.model.constants.Status.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return paymentProviderRepository.save(provider);
    }

    @Override
    public void deletePaymentProvider(Long id) {
        validateId(id);
        PaymentProvider provider = paymentProviderRepository.findById(id)
                .orElseThrow(() -> new HttpNotFound("Payment provider not found with id: " + id));
        paymentProviderRepository.delete(provider);
    }

    private void validateRequestDTO(PaymentProviderRequestDTO requestDTO) {
        if (requestDTO.getName() == null || requestDTO.getName().trim().isEmpty()) {
            throw new HttpBadRequest("Name cannot be blank");
        }
        if (requestDTO.getCode() == null || requestDTO.getCode().trim().isEmpty()) {
            throw new HttpBadRequest("Code cannot be empty");
        }
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) {
            throw new HttpBadRequest("ID must be a valid number");
        }
    }
}