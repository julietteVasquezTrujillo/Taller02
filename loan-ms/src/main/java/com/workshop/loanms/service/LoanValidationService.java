package com.workshop.loanms.service;


import com.workshop.loan.model.LoanValidationRequest;
import com.workshop.loan.model.LoanValidationResult;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class LoanValidationService {

    private final Clock clock;

    public LoanValidationService(Clock clock) {
        this.clock = clock;
    }

    /**
     * Validate request asynchronously (reactive).
     */
    public Mono<LoanValidationResult> validate(LoanValidationRequest req) {
        return Mono.just(req).map(this::applyRules);
    }

    private LoanValidationResult applyRules(LoanValidationRequest req) {
        List<LoanValidationResult.ReasonsEnum> reasons = new ArrayList<>();

        Double salary = req.getMonthlySalary();
        Double amount = req.getRequestedAmount();
        Integer months = req.getTermMonths();

        // R4: datos validos, monthlySalary > 0, requestedAmount > 0
        if (salary == null || salary <= 0) {
            reasons.add(LoanValidationResult.ReasonsEnum.DATOS_INVALIDOS);
        }
        if (amount == null || amount <= 0) {
            if (!reasons.contains(LoanValidationResult.ReasonsEnum.DATOS_INVALIDOS)) {
                reasons.add(LoanValidationResult.ReasonsEnum.DATOS_INVALIDOS);
            }
        }

        // R2: Plazo máximo y mínimo entre 1-36 meses
        if (months == null || months < 1 || months > 36) {
            reasons.add(LoanValidationResult.ReasonsEnum.PLAZO_MAXIMO_SUPERADO);
        }

        // Pago mensual
        BigDecimal monthlyPayment = BigDecimal.ZERO;
        if (amount != null && months != null && months > 0) {
            monthlyPayment = BigDecimal.valueOf(amount)
                    .divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
        }

        // R3: Capacidad de pago, cuota <= 40% del salario
        if (salary != null && monthlyPayment.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal maxPayment = BigDecimal.valueOf(salary)
                    .multiply(new BigDecimal("0.40"))
                    .setScale(2, RoundingMode.HALF_UP);
            if (monthlyPayment.compareTo(maxPayment) > 0) {
                reasons.add(LoanValidationResult.ReasonsEnum.CAPACIDAD_INSUFICIENTE);
            }
        }

        // R1: último préstamo en los últimos 3 meses (JsonNullable<LocalDate>)
        LocalDate cutoff = LocalDate.now(clock).minusMonths(3);
        LocalDate last = (req.getLastLoanDate() != null && req.getLastLoanDate().isPresent())
                ? req.getLastLoanDate().get() : null;
        if (last != null && !last.isBefore(cutoff)) {
            reasons.add(LoanValidationResult.ReasonsEnum.HAS_RECENT_LOANS);
        }

        // Distintos y salida
        List<LoanValidationResult.ReasonsEnum> unique = reasons.stream().distinct().toList();

        LoanValidationResult out = new LoanValidationResult();
        out.setEligible(unique.isEmpty());
        out.setReasons(unique);             // <-- ahora es List<ReasonsEnum>
        out.setMonthlyPayment(monthlyPayment.setScale(2, RoundingMode.HALF_UP).doubleValue());
        return out;
    }
}
