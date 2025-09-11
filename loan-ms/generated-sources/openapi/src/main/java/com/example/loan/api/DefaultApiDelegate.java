package com.workshop.loan.api;

import com.workshop.loan.model.LoanValidationRequest;
import com.workshop.loan.model.LoanValidationResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.springframework.http.codec.multipart.Part;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import jakarta.annotation.Generated;

/**
 * A delegate to be called by the {@link DefaultApiController}}.
 * Implement this interface with a {@link org.springframework.stereotype.Service} annotated class.
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.6.0")
public interface DefaultApiDelegate {

    default Optional<NativeWebRequest> getRequest() {
        return Optional.empty();
    }

    /**
     * POST /loan-validations : Valida una solicitud de préstamo
     *
     * @param loanValidationRequest  (required)
     * @return Resultado de la validación (status code 200)
     *         or Petición inválida (status code 400)
     * @see DefaultApi#validateLoan
     */
    default Mono<ResponseEntity<LoanValidationResult>> validateLoan(Mono<LoanValidationRequest> loanValidationRequest,
        ServerWebExchange exchange) {
        Mono<Void> result = Mono.empty();
        exchange.getResponse().setStatusCode(HttpStatus.NOT_IMPLEMENTED);
        for (MediaType mediaType : exchange.getRequest().getHeaders().getAccept()) {
            if (mediaType.isCompatibleWith(MediaType.valueOf("application/json"))) {
                String exampleString = "{ \"reasons\" : [ \"HAS_RECENT_LOANS\", \"HAS_RECENT_LOANS\" ], \"monthlyPayment\" : 0.08008281904610115, \"eligible\" : true }";
                result = ApiUtil.getExampleResponse(exchange, MediaType.valueOf("application/json"), exampleString);
                break;
            }
        }
        return result.then(loanValidationRequest).then(Mono.empty());

    }

}
