package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.in.DTOs.cart.AddCartItemDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.cart.CartItemResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.cart.CartResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.cart.UpdateCartItemDTO;
import com.deliciastuty.backend.application.domain.exceptions.InsufficientStockException;
import com.deliciastuty.backend.application.domain.exceptions.ProductNotFoundException;
import com.deliciastuty.backend.application.domain.objects.Cart;
import com.deliciastuty.backend.application.domain.objects.CartItem;
import com.deliciastuty.backend.application.domain.objects.Product;
import com.deliciastuty.backend.application.domain.ports.in.CartUseCases;
import com.deliciastuty.backend.application.domain.ports.out.CartOutputPort;
import com.deliciastuty.backend.application.domain.ports.out.ProductOutputPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService implements CartUseCases {
    private final CartOutputPort cartOutputPort;
    private final ProductOutputPort productOutputPort;

    @Override
    public CartResponseDTO getCart(String userId) {
        Cart cart = cartOutputPort.getCart(userId);
        List<CartItemResponseDTO> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cart.getItems()) {
            Optional<Product> productOpt = productOutputPort.findOneById(item.getProductId());

            // produto apagado ou desativado: limpa do carrinho
            if (productOpt.isEmpty() || !Boolean.TRUE.equals(productOpt.get().getActive())) {
                cartOutputPort.removeItem(userId, item.getProductId());
                continue;
            }

            Product p = productOpt.get();
            BigDecimal subtotal = p.getValue().multiply(BigDecimal.valueOf(item.getQuantity()));
            total = total.add(subtotal);
            items.add(new CartItemResponseDTO(
                    p.getId(), p.getName(), p.getImageUrl(),
                    p.getValue(), item.getQuantity(), subtotal));
        }

        return new CartResponseDTO(items, total);
    }

    @Override
    public CartResponseDTO addItem(String userId, AddCartItemDTO dto) {
        Product product = findActiveProduct(dto.productId());

        int current = currentQuantity(userId, dto.productId());
        assertStock(product, current + dto.quantity());

        cartOutputPort.addItem(userId, dto.productId(), dto.quantity());
        return getCart(userId);
    }

    @Override
    public CartResponseDTO updateItem(String userId, String productId, UpdateCartItemDTO dto) {
        if (dto.quantity() > 0) {
            Product product = findActiveProduct(productId);
            assertStock(product, dto.quantity());
        }

        cartOutputPort.updateQuantity(userId, productId, dto.quantity());
        return getCart(userId);
    }

    @Override
    public CartResponseDTO removeItem(String userId, String productId) {
        cartOutputPort.removeItem(userId, productId);
        return getCart(userId);
    }

    @Override
    public void clearCart(String userId) {
        cartOutputPort.clear(userId);
    }

    private Product findActiveProduct(String productId) {
        Product product = productOutputPort.findOneById(productId).orElseThrow(() ->
                new ProductNotFoundException("The product with these parameters was not found"));

        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new ProductNotFoundException("The product with these parameters was not found");
        }
        return product;
    }

    private void assertStock(Product product, int requested) {
        if (product.getAmount() == null || requested > product.getAmount()) {
            throw new InsufficientStockException("Requested quantity exceeds available stock");
        }
    }

    private int currentQuantity(String userId, String productId) {
        return cartOutputPort.getCart(userId).getItems().stream()
                .filter(i -> i.getProductId().equals(productId))
                .mapToInt(CartItem::getQuantity)
                .findFirst()
                .orElse(0);
    }
}
