package com.workshop.loanms.controller;

import com.workshop.loan.api.DefaultApiDelegate;

import com.workshop.loan.model.LoanValidationRequest;
import com.workshop.loan.model.LoanValidationResult;
import com.workshop.loanms.service.LoanValidationService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;


@Service
@RequiredArgsConstructor
public class LoanValidationController implements DefaultApiDelegate {

    private final LoanValidationService service;

    @Override
    public Mono<ResponseEntity<LoanValidationResult>> validateLoan(
            Mono<LoanValidationRequest> body, ServerWebExchange ex) {
        return body.flatMap(service::validate).map(ResponseEntity::ok);
    }
}
