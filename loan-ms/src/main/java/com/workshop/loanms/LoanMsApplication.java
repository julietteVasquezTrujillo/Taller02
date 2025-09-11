package com.workshop.loanms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(
        scanBasePackages = {
                "com.workshop.loan",     // paquetes GENERADOS (Api, Controller generado, modelos)
                "com.workshop.loanms"    // tu código (controller/service/config)
        }
)
public class LoanMsApplication {
    public static void main(String[] args) {
        SpringApplication.run(LoanMsApplication.class, args);
    }
}
