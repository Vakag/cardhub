package com.gopivaka.cardhub.controller;

import com.gopivaka.cardhub.dto.PaymentDto;
import com.gopivaka.cardhub.dto.PaymentRequest;
import com.gopivaka.cardhub.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentDto makePayment(@Valid @RequestBody PaymentRequest request) {
        return paymentService.makePayment(request);
    }
}
