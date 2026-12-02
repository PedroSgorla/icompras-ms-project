package io.github.pedrosgorla.icompras.pedidos.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackages = "io.github.pedrosgorla.icompras.pedidos.client")
public class ClientsConfig {
}
