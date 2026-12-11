package com.twinstech.ecom.service;

import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public interface RedisJWTService {
    boolean isBlacklisted(String token);

    Optional<String> getUsernameFromToken(String token);


}
