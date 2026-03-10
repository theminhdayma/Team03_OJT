package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.PaymentProviderRequestDTO;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.model.PaymentProvider;

public interface IPaymentProviderService {

    PagedResponse<PaymentProvider> getAllPaymentProviders(int page, int size);

    PaymentProvider createPaymentProvider(PaymentProviderRequestDTO requestDTO);

    void deletePaymentProvider(Long id);

}