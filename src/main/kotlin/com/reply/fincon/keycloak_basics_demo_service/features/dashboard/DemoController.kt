package com.reply.fincon.keycloak_basics_demo_service.features.dashboard

import com.reply.fincon.keycloak_basics_demo_service.features.dashboard.DemoController.Companion.ENDPOINT
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.security.access.annotation.Secured
import org.springframework.web.ErrorResponseException
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.client.RestClientResponseException

@RestController
@RequestMapping(ENDPOINT)
class DemoController {
    companion object {
        const val ENDPOINT = "/api/demo"
    }

    @GetMapping(value = ["/unauthenticated"], produces = ["application/json"])
    fun getUnauthenticated(): String {
        return "{ \"result\": \"successful\" }"
    }

    @GetMapping(value = ["/deny"], produces = ["application/json"])
    fun getDeny(): String {
        return "{ \"result\": \"successful\" }"
    }

    @GetMapping(value = ["/authenticated"], produces = ["application/json"])
    fun getAuthenticated(): String {
        return "{ \"result\": \"successful\" }"
    }

    @Secured("ROLE_demo")
    @GetMapping(value = ["/realm/authenticated-with-demo-role"], produces = ["application/json"])
    fun getAuthenticatedWithDemoRealmRole(): String {
        return "{ \"result\": \"successful\" }"
    }

    @Secured("ROLE_unowned")
    @GetMapping(value = ["/realm/authenticated-with-unowned-role"], produces = ["application/json"])
    fun getAuthenticatedWithUnownedRole(): String {
        return "{ \"result\": \"successful\" }"
    }

    @Secured("ROLE_keycloak-basics-demo-web-app_demo")
    @GetMapping(value = ["/web/authenticated-with-demo-role"], produces = ["application/json"])
    fun getAuthenticatedWithDemoWebRole(): String {
        return "{ \"result\": \"successful\" }"
    }

    @Secured("ROLE_keycloak-basics-demo-mobile-app_demo")
    @GetMapping(value = ["/mobile/authenticated-with-demo-role"], produces = ["application/json"])
    fun getAuthenticatedWithDemoMobileRole(): String {
        return "{ \"result\": \"successful\" }"
    }
}