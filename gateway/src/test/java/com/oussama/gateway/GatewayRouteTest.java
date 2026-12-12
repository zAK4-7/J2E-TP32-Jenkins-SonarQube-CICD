package com.oussama.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteLocator;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "eureka.client.enabled=false")
class GatewayRouteTest {

    @Autowired
    private RouteLocator routeLocator;

    @Test
    void declaresCarAndClientRoutes() {
        assertThat(routeLocator.getRoutes()
                .map(route -> route.getId())
                .collectList()
                .block())
                .contains("car-service", "client-service");
    }
}