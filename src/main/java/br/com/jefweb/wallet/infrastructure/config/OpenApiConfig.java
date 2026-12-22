package br.com.jefweb.wallet.infrastructure.config;

import java.util.Comparator;
import java.util.List;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {
    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI walletOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Wallet API")
                .description("API REST para gestão de contas, usuários e autenticação com JWT e Redis.")
                .version("1.0.0"))
            .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
            .components(new Components()
                .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                    .name(SECURITY_SCHEME_NAME)
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")));
    }

    @Bean
    public OpenApiCustomizer sortTagsCustomizer() {
        List<String> order = List.of("Autenticação", "Contas bancárias");

        return openApi -> {
            if (openApi.getTags() == null) {
                return;
            }
            openApi.getTags().sort(Comparator.comparingInt(tag -> {
                int idx = order.indexOf(tag.getName());
                return idx == -1 ? Integer.MAX_VALUE : idx;
            }));
        };
    }

    @Bean
    public OpenApiCustomizer sortOperationsCustomizer() {
        List<String> operationOrder = List.of("authLogin", "authLogout", "authLogoutAll");

        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }

            Paths sortedPaths = new Paths();
            openApi.getPaths().entrySet().stream()
                .sorted(Comparator.comparingInt(entry -> operationRank(entry.getValue(), operationOrder)))
                .forEach(entry -> sortedPaths.put(entry.getKey(), entry.getValue()));

            openApi.setPaths(sortedPaths);
        };
    }

    private int operationRank(PathItem pathItem, List<String> order) {
        return pathItem.readOperations().stream()
            .map(Operation::getOperationId)
            .filter(id -> id != null && order.contains(id))
            .mapToInt(order::indexOf)
            .min()
            .orElse(Integer.MAX_VALUE);
    }
}
