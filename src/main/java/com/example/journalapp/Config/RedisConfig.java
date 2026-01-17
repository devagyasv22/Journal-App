package com.example.journalapp.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate redisTemplate(RedisConnectionFactory factory) {

        // 1. Create the Template
        RedisTemplate redisTemplate = new RedisTemplate<>();

        // 2. Connect it to Redis
        redisTemplate.setConnectionFactory(factory);

        // 3. Set the Serializers (The Important Part!)
        // This makes keys (like "email") readable text instead of binary garbage
        redisTemplate.setKeySerializer(new StringRedisSerializer());

        // This makes values (like "gmail.com") readable text
        redisTemplate.setValueSerializer(new StringRedisSerializer());

        return redisTemplate;
    }
}