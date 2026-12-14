package com.ad.api_gateway.config;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class RoleConvertor implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Override
    public Collection<GrantedAuthority> convert(Jwt source) {

        Map<String , Object> realmAccessMap=(Map<String, Object>) source.getClaims().get("realm_access");

        List<String> roleList = (List<String>) realmAccessMap.get("roles");

        Collection<GrantedAuthority> authoritiesList = roleList.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                // .collect(Collectors.toSet());
                .collect(Collectors.toList());
        return authoritiesList;

        
    }

}
