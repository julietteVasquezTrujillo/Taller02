package com.workshop.loanms.service;

import com.workshop.loan.model.LoanValidationRequest;
import com.workshop.loan.model.LoanValidationResult;
import com.workshop.loan.model.LoanValidationResult.ReasonsEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;
import reactor.test.StepVerifier;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class LoanValidationServiceTest {

    private LoanValidationService service;

    private final Clock fixedClock = Clock.fixed(
            Instant.parse("2025-06-15T00:00:00Z"), ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        service = new LoanValidationService(fixedClock);
    }

    private LoanValidationRequest baseRequest() {
        LoanValidationRequest req = new LoanValidationRequest();
        req.setMonthlySalary(2500d);
        req.setRequestedAmount(6000d);
        req.setTermMonths(24);
        req.setLastLoanDate(JsonNullable.of(LocalDate.of(2025, 1, 1)));
        return req;
    }

    @Test
    @DisplayName("Debe ser elegible y calcular cuota 250.00 con entrada válida")
    void validate_ok_eligibleTrue_payment250() {
        // Arrange (Configurar el escenario)
        LoanValidationRequest req = baseRequest();

        // Act (Ejecutar la acción)
        var resultMono = service.validate(req);

        // Assert (Verificar el resultado)
        StepVerifier.create(resultMono)
                .assertNext(result -> {
                    assertThat(result.getEligible()).isTrue();
                    assertThat(result.getReasons()).isEmpty();
                    assertThat(result.getMonthlyPayment()).isEqualTo(250.00);
                })
                .verifyComplete();
    }
    @Test
    @DisplayName("Debe marcar PLAZO_MAXIMO_SUPERADO si termMonths < 1")
    void validate_termMonthsLessThan1_addsReason() {
        LoanValidationRequest req = baseRequest();
        req.setTermMonths(0);

        StepVerifier.create(service.validate(req))
                .assertNext(result -> {
                    assertThat(result.getEligible()).isFalse();
                    assertThat(result.getReasons()).contains(ReasonsEnum.PLAZO_MAXIMO_SUPERADO);
                })
                .verifyComplete();
    }
    @Test
    @DisplayName("Debe ser elegible si la cuota es exactamente 40% del salario")
    void validate_monthlyPaymentEquals40Percent_isValid() {
        LoanValidationRequest req = baseRequest();
        req.setMonthlySalary(2500d);   // 40% = 1000
        req.setRequestedAmount(1000d);
        req.setTermMonths(1);

        StepVerifier.create(service.validate(req))
                .assertNext(result -> {
                    assertThat(result.getEligible()).isTrue();
                    assertThat(result.getReasons()).isEmpty();
                    assertThat(result.getMonthlyPayment()).isEqualTo(1000.00);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe marcar CAPACIDAD_INSUFICIENTE cuando 40% del salario < cuota")
    void validate_capacityExceeded_addsReasonAndIneligible() {
        // Arrange
        LoanValidationRequest req = baseRequest();
        req.setMonthlySalary(500d); // 40% = 200 < 250

        // Act
        var resultMono = service.validate(req);

        // Assert
        StepVerifier.create(resultMono)
                .assertNext(result -> {
                    assertThat(result.getEligible()).isFalse();
                    // Si 'reasons' es List<ReasonsEnum>
                    assertThat(result.getReasons()).contains(ReasonsEnum.CAPACIDAD_INSUFICIENTE);
                    // Si fuera List<String>, usa:
                    // assertThat(result.getReasons()).contains("CAPACIDAD_INSUFICIENTE");
                })
                .verifyComplete();
    }


    @Test
    @DisplayName("Debe marcar PLAZO_MAXIMO_SUPERADO si termMonths > 36")
    void validate_termMonthsGreaterThan36_addsReason() {
        LoanValidationRequest req = baseRequest();
        req.setTermMonths(37);

        StepVerifier.create(service.validate(req))
                .assertNext(result -> {
                    assertThat(result.getEligible()).isFalse();
                    assertThat(result.getReasons()).contains(ReasonsEnum.PLAZO_MAXIMO_SUPERADO);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe marcar HAS_RECENT_LOANS si la fecha es dentro de 3 meses (incl.)")
    void validate_recentLoan_isWithin3Months_addsReason() {
        // Arrange
        LoanValidationRequest req = baseRequest();
        req.setLastLoanDate(JsonNullable.of(LocalDate.of(2025, 3, 15))); // cutoff inclusivo

        // Act
        var resultMono = service.validate(req);

        // Assert
        StepVerifier.create(resultMono)
                .assertNext(result -> {
                    assertThat(result.getEligible()).isFalse();
                    assertThat(result.getReasons()).contains(ReasonsEnum.HAS_RECENT_LOANS);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe marcar DATOS_INVALIDOS con monto solicitado 0")
    void validate_invalidData_addsDatosInvalidos() {
        // Arrange
        LoanValidationRequest req = baseRequest();
        req.setRequestedAmount(0d);

        // Act
        var resultMono = service.validate(req);

        // Assert
        StepVerifier.create(resultMono)
                .assertNext(result -> {
                    assertThat(result.getEligible()).isFalse();
                    assertThat(result.getReasons()).contains(ReasonsEnum.DATOS_INVALIDOS);
                })
                .verifyComplete();
    }
}
