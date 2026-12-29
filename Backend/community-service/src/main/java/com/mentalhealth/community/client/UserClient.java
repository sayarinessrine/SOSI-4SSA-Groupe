package com.mentalhealth.community.client;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
/** Feign synchrone vers User — vérifie que l'utilisateur existe. Fallback : mode dégradé, on journalise et on continue. */
@FeignClient(name = "${clients.user.name:user-service}", fallback = UserClientFallback.class)
public interface UserClient {
    @GetMapping("/api/users/{id}")
    Map<String,Object> getUserById(@PathVariable("id") String id);
}
