package com.example.wallet.api;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;
import io.swagger.v3.oas.models.Paths;
import org.springdoc.core.customizers.OpenApiCustomizer;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI walletOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Wallet API")
                        .version("v1")
                        .description("Create accounts, deposit paise, transfer funds, and check balances."));
    }


    @Bean
    public OpenApiCustomizer walletEndpointOrder() {
        return openApi -> {
            Paths orderedPaths = new Paths();
            List.of(
                            "/api/v1/accounts",
                            "/api/v1/accounts/{accountId}/balance",
                            "/api/v1/accounts/{accountId}/deposits",
                            "/api/v1/transfers")
                    .forEach(path -> {
                        if (openApi.getPaths().containsKey(path)) {
                            orderedPaths.addPathItem(path, openApi.getPaths().get(path));
                        }
                    });
            openApi.getPaths().forEach((path, pathItem) -> orderedPaths.putIfAbsent(path, pathItem));
            openApi.setPaths(orderedPaths);
        };
    }
}
