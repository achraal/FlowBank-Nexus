package com.achraf.ebankservice;

import com.achraf.ebankservice.dto.BankAccountRequestDTO;
import com.achraf.ebankservice.service.EbankService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableFeignClients
public class EbankServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EbankServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner commandLineRunner(EbankService ebankService) {
        return args -> {
            if (ebankService.getAllBankAccounts().isEmpty()) {
                for (long i = 1; i <= 3; i++) {
                    for (int j = 0; j < 5; j++) {
                        ebankService.save(new BankAccountRequestDTO(
                                10000 + Math.random() * 60000,
                                Math.random() > 0.5 ? "CURRENT_ACCOUNT" : "SAVING_ACCOUNT",
                                i
                        ));
                    }
                }
            }
        };
    }
}
