package com.ad.api_gateway.config;

import java.time.Duration;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import com.netflix.discovery.util.RateLimiter;

import io.micrometer.core.instrument.binder.http.HttpMethods;
import reactor.core.publisher.Mono;

@Configuration 
public class GatewayConfig {

    @Bean 
    public RouteLocator routes(RouteLocatorBuilder builder){

        return builder.routes().route(
                                        "food-service", //id
                                        route -> route.path("/foods/**") //predicate scope
                                                        .filters( f -> f.rewritePath("/foods/?(?<remaining>.*)", "/${remaining}")
                                                                        .circuitBreaker(circuitBreakerConfig -> 
                                                                                                        circuitBreakerConfig.setName("circuitBreakerFood")
                                                                                                                        .setFallbackUri("forward:/circuitBreaker/fallback/food")
                                                                                        )
                                                                        .retry(retryConfig ->
                                                                                    retryConfig.setRetries(3)
                                                                                                .setMethods(HttpMethod.GET)
                                                                                                .setBackoff(
                                                                                                    Duration.ofMillis(100),
                                                                                                    Duration.ofMillis(800),
                                                                                                    2
                                                                                                )

                                                                            )

                                                                        .requestRateLimiter(rateConfig ->
                                                                                                        rateConfig.setRateLimiter(rateLimiter())
                                                                                                                    .setKeyResolver(keyResolver())
                                                                            )
                                                                )
                                                        .uri("lb://food-service")
                                    )
                                .route(
                                    
                                        "restaurant-service", //id
                                        route -> route.path("/restaurants/**") //predicate scope
                                                        // .filters( f -> f.rewritePath("/restaurants/?(?<remaining>.*)", "/${remaining}").addRequestHeader("ExtraValue", "SAMOSA"))
                                                        
                                                        .filters( f -> f.rewritePath("/restaurants/?(?<remaining>.*)", "/${remaining}")
                                                                        .circuitBreaker(circuitBreakerConfig -> circuitBreakerConfig.setName("circuitBreakerRestaurant")
                                                                                                                                    .setFallbackUri("forward:/circuitBreaker/fallback/restaurant")
                                                                                        )
                                                                        .retry(retryConfig ->
                                                                                    retryConfig.setRetries(3)
                                                                                                .setMethods(HttpMethod.GET)
                                                                                                .setBackoff(
                                                                                                    Duration.ofMillis(100),
                                                                                                    Duration.ofMillis(800),
                                                                                                    2
                                                                                                )

                                                                            )

                                                                )
                                                        // .filters( f -> f.rewritePath("/restaurants/?(?<remaining>.*)", "/${remaining}")
                                                        //         )
                                                        .uri("lb://restaurant-service")

                                )
                                .build();

    } 

    //Key Resolver
    // if you want to limit based on IP
    @Bean
    public KeyResolver keyResolver(){

        return exchange -> Mono.just(
                                    exchange.getRequest()
                                            .getRemoteAddress()
                                            .getAddress()
                                            .getHostAddress()
                                );
    }

    //  Rate limiter bean
    ////  using Redis Rate Limiter
    ///  
    @Bean
    public RedisRateLimiter rateLimiter(){
        return new RedisRateLimiter(1, 1, 1);   // RedisRateLimiter(int defaultReplenishRate, long defaultBurstCapacity, int defaultRequestedTokens)
    } 
}
