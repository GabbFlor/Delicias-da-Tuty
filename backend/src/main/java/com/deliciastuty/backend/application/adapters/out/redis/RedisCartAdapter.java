package com.deliciastuty.backend.application.adapters.out.redis;

import com.deliciastuty.backend.application.domain.objects.Cart;
import com.deliciastuty.backend.application.domain.objects.CartItem;
import com.deliciastuty.backend.application.domain.ports.out.CartOutputPort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Component
@RequiredArgsConstructor
public class RedisCartAdapter implements CartOutputPort {
    private static final String PREFIX = "cart:";
    private static final Duration TTL = Duration.ofDays(30);

    private final StringRedisTemplate redis;

    private String key(String userId) {
        return PREFIX + userId;
    }

    @Override
    public void addItem(String userId, String productId, int quantity) {
        redis.opsForHash().increment(key(userId), productId, quantity);
        redis.expire(key(userId), TTL);
    }

    @Override
    public void updateQuantity(String userId, String productId, int quantity) {
        if (quantity <= 0) {
            removeItem(userId, productId);
            return;
        }
        redis.opsForHash().put(key(userId), productId, String.valueOf(quantity));
        redis.expire(key(userId), TTL);
    }

    @Override
    public void removeItem(String userId, String productId) {
        redis.opsForHash().delete(key(userId), productId);
    }

    @Override
    public Cart getCart(String userId) {
        List<CartItem> items = redis.opsForHash().entries(key(userId)).entrySet().stream()
                .map(e -> new CartItem(
                        e.getKey().toString(),
                        Integer.parseInt(e.getValue().toString())))
                .toList();
        return new Cart(userId, items);
    }

    @Override
    public void clear(String userId) {
        redis.delete(key(userId));
    }
}
