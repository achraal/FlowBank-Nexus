package com.achraf.customerservice;

import com.achraf.customerservice.dto.CustomerRequestDTO;
import com.achraf.customerservice.service.CustomerService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class CustomerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner commandLineRunner(CustomerService customerService) {
        return args -> {
            if (customerService.getAllCustomers().isEmpty()) {
                List<String> names = List.of("Mohamed", "Achraf", "Nabil");
                names.forEach(name ->
                        customerService.saveCustomer(new CustomerRequestDTO(name, name.toLowerCase() + "@gmail.com"))
                );
            }
        };
    }
}
