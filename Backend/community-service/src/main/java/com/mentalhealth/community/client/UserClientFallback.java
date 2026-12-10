package com.mentalhealth.community.client;
import org.springframework.stereotype.Component;
import java.util.*;
@Component
public class UserClientFallback implements UserClient {
    @Override public Map<String,Object> getUserById(String id){
        System.out.println("[FEIGN FALLBACK] User indisponible, on continue en mode degrade pour id=" + id);
        return Map.of("id", id, "fallback", true);
    }
}
