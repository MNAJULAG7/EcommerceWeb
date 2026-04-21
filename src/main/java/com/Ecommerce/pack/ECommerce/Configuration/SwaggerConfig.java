//package com.Ecommerce.pack.ECommerce.Configuration;
//
//import io.swagger.v3.oas.models.Components;
//import io.swagger.v3.oas.models.ExternalDocumentation;
//import io.swagger.v3.oas.models.OpenAPI;
//import io.swagger.v3.oas.models.info.Contact;
//import io.swagger.v3.oas.models.info.Info;
//import io.swagger.v3.oas.models.info.License;
//import io.swagger.v3.oas.models.security.SecurityRequirement;
//import io.swagger.v3.oas.models.security.SecurityScheme;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//public class SwaggerConfig {
//    @Bean
//    public OpenAPI swaggerAuthentication()
//    {
//        SecurityScheme bearerScheme = new SecurityScheme()
//                .type(SecurityScheme.Type.HTTP)
//                .scheme("bearer")
//                .bearerFormat("JWT")
//                .description("JWT bearer Token");
//        SecurityRequirement bearerRequirement = new SecurityRequirement()
//                .addList("Bearer Authentication");
//
//        return new OpenAPI()
//                .info(new Info()
//                        .title("Ecommerce platform and learning")
//                        .version("1.0")
//                        .description("this is my first project")
//                        .license(new License().name("Apache 2.0").url("www.google.com"))
//                        .contact(new Contact().name("Manjula").email("abc@gamil.com"))
//                )
//                .externalDocs(new ExternalDocumentation().
//                        description("project documentation")
//                        .url("www.google.com"))
//                .components(new Components().addSecuritySchemes("Bearer Authentication",bearerScheme))
//                .addSecurityItem(bearerRequirement);
//
//    }
//}
