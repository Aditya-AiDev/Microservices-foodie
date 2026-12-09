package com.ad.api_gateway.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

@RestController
public class FallController {

    @RequestMapping("/circuitBreaker/fallback/food")
    public Mono<String> circuitBreakerFoodfallback(){
        return Mono.just("Food service is down. Contact to service provider.");     
    }

    
    @RequestMapping("/circuitBreaker/fallback/restaurant")
    public Mono<String> circuitBreakerRestaurantfallback(){
        return Mono.just("Restaurant service is down. Contact to service provider.");     
    }

}
