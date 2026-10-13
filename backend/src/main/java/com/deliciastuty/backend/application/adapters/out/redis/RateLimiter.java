package com.deliciastuty.backend.application.adapters.out.redis;

import com.deliciastuty.backend.application.domain.enums.RateLimitPolicy;
import com.deliciastuty.backend.application.domain.exceptions.TooManyAttemptsException;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class RateLimiter {
    private final ProxyManager<String> proxyManager;

    private Bucket getBucket(RateLimitPolicy policy, String key) {
        String bucketKey = "rl:" + policy.name() + ":" + key;

        return proxyManager.builder().build(bucketKey, () ->
                BucketConfiguration.builder()
                        .addLimit(limit -> limit
                                .capacity(policy.getCapacity())
                                .refillIntervally(policy.getCapacity(), policy.getWindow()))
                        .build()
        );
    }

    // verifica se ainda tem token, se não, dispara exception
    public void assertNotBlock(RateLimitPolicy policy, String key) {
        Bucket bucket = getBucket(policy, key);
//        System.out.println("Numero de tokens disponíveis no bucket: " + bucket.getAvailableTokens());
        if(bucket.getAvailableTokens() < 1) {
            long secconds = Math.max(1, TimeUnit.NANOSECONDS.toSeconds(
                    bucket.estimateAbilityToConsume(1).getNanosToWaitForRefill()));

            throw new TooManyAttemptsException("Too many attempts, plase wait " + secconds + " secconds and try again");
        }
    }

    // consome um token (chamado na falha)
    public void recordFailure(RateLimitPolicy policy, String key) {
//        System.out.println("Tentando consumir um token: policy -> " + policy + " | key: " + key);
        getBucket(policy, key).tryConsume(1);
    }

    // reseta todos os tokens (situação em que o usuário logou-se com sucesso)
    public void recordSuccess(RateLimitPolicy policy, String key) {
        getBucket(policy, key).reset();
    }


    // metodos utilitários para tratar as keys do redis
    public static String loginKey(String email, String ip) {
        return email.trim().toLowerCase() + "|" + ip;
    }
    public static String emailKey(String email) {
        return email.trim().toLowerCase();
    }
}
