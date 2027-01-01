package com.achraf.creditservice;

import com.achraf.creditservice.mcp.CreditMcpTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CreditServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CreditServiceApplication.class, args);
    }

    @Bean
    public ToolCallbackProvider creditTools(CreditMcpTools creditMcpTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(creditMcpTools)
                .build();
    }
}
