package com.workshop.loanms.controller;

import com.workshop.loan.api.DefaultApiDelegate;
import com.workshop.loan.model.LoanValidationRequest;
import com.workshop.loan.model.LoanValidationResult;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Service
public class LoanValidationController implements DefaultApiDelegate {
    @Override
    public Mono<ResponseEntity<LoanValidationResult>> validateLoan(Mono<LoanValidationRequest> loanValidationRequest,
                                                                    ServerWebExchange exchange) {

        return loanValidationRequest
                .map(req -> new LoanValidationResult()
                        .eligible(true)
                        .reasons(java.util.Collections.emptyList())
                        .monthlyPayment(0.0))
                .map(ResponseEntity::ok);
    }
}
