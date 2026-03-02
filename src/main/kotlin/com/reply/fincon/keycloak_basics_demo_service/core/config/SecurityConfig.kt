package com.reply.fincon.keycloak_basics_demo_service.core.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.core.convert.converter.Converter
import org.springframework.security.authentication.AbstractAuthenticationToken
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter
import org.springframework.security.web.SecurityFilterChain

@Configuration
// https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html#use-secured
@EnableMethodSecurity(securedEnabled = true)
class SecurityConfig {

    @Bean
    @Order(Ordered.LOWEST_PRECEDENCE)
    fun baseFilter(http: HttpSecurity): SecurityFilterChain {
        return http
            .securityMatcher("/**")
            .cors { }
            .authorizeHttpRequests { http -> http.anyRequest().fullyAuthenticated() }
            .oauth2ResourceServer { resourceServerConfigurer ->
                resourceServerConfigurer.jwt { jwtConfigurer ->
                    jwtConfigurer.jwtAuthenticationConverter(KeycloakAuthenticationConverter())
                }
            }
            .build()
    }

    @Bean
    @Order(1)
    fun unauthenticatedFilter(http: HttpSecurity): SecurityFilterChain {
        return http
            .securityMatcher("/api/demo/unauthenticated")
            .cors { }
            .authorizeHttpRequests { http -> http.anyRequest().permitAll() }
            .build()
    }

    @Bean
    @Order(2)
    fun unauthorizedFilter(http: HttpSecurity): SecurityFilterChain {
        return http
            .securityMatcher("/api/demo/deny")
            .cors { }
            .authorizeHttpRequests { http -> http.anyRequest().denyAll() }
            .build()
    }

    class KeycloakAuthenticationConverter : Converter<Jwt, AbstractAuthenticationToken> {
        companion object {
            const val ROLE_PREFIX = "ROLE_"
        }

        override fun convert(jwt: Jwt): AbstractAuthenticationToken {
            val authorities = mutableSetOf<GrantedAuthority>()

            // Default scope handling
            val defaultConverter = JwtGrantedAuthoritiesConverter()
            authorities.addAll(defaultConverter.convert(jwt))

            // Realm roles
            val realmRoles: List<String>? = (jwt.claims["realm_access"] as? Map<*, *>)?.get("roles") as? List<String>
            realmRoles?.forEach { authorities.add(SimpleGrantedAuthority("$ROLE_PREFIX$it")) }

            // Client roles
            val resourceAccess = jwt.claims["resource_access"] as? Map<*, *>
            resourceAccess?.forEach { (clientName, rolesMap) ->
                val rolesList = (rolesMap as? Map<*, *>)?.get("roles") as? List<String>
                rolesList?.forEach { role ->
                    // Optional: prefix client roles with client name
                    authorities.add(SimpleGrantedAuthority("$ROLE_PREFIX${clientName}_$role"))
                }
            }
            return JwtAuthenticationToken(jwt, authorities)
        }
    }
}