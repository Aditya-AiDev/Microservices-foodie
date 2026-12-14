package com.ad.api_gateway.config;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;

import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;

import reactor.core.publisher.Mono;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {


    private RoleConvertor roleConvertor;
    
    @Autowired 
    public SecurityConfig(RoleConvertor roleConvertor) {
        this.roleConvertor = roleConvertor;
    }


    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity httpSecurity){

        // Configurations for SecurityWebFilterChain and its customizer;

        httpSecurity.cors( e-> e.disable())
                    .csrf(e -> e.disable())
                    .authorizeExchange(exchange -> exchange.pathMatchers(HttpMethod.GET).permitAll()
                                                            .pathMatchers("/foods/**").hasRole("ADMIN")
                                                            .pathMatchers("/restaurants/**").hasRole("ADMIN")
                                                            .anyExchange().authenticated()
                    )
                    // .oauth2ResourceServer(config -> config.jwt(Customizer.withDefaults()));
                    .oauth2ResourceServer(config -> config.jwt(
                                                                jwt -> jwt.jwtAuthenticationConverter(roleExtractor())

                                                                )
                    );


        return httpSecurity.build();

    }


    ////

    public Converter<Jwt, Mono<AbstractAuthenticationToken>> roleExtractor(){

        JwtAuthenticationConverter convertor = new JwtAuthenticationConverter();

        convertor.setJwtGrantedAuthoritiesConverter(roleConvertor);

        return new  ReactiveJwtAuthenticationConverterAdapter(convertor) ;
    } 

}
