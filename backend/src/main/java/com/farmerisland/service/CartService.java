package com.farmerisland.service;

import com.farmerisland.domain.entity.CartItem;
import com.farmerisland.domain.entity.Product;
import com.farmerisland.domain.entity.User;
import com.farmerisland.dto.cart.CartItemDto;
import com.farmerisland.dto.cart.CartUpdateRequest;
import com.farmerisland.exception.ApiException;
import com.farmerisland.mapper.EntityMapper;
import com.farmerisland.repository.CartItemRepository;
import com.farmerisland.repository.ProductRepository;
import com.farmerisland.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public List<CartItemDto> getCart(Long userId) {
        return cartItemRepository.findByUserId(userId).stream()
                .map(mapper::toCartItemDto)
                .toList();
    }

    @Transactional
    public List<CartItemDto> addOrUpdate(Long userId, CartUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ApiException("Product not found", HttpStatus.NOT_FOUND));

        if (!Boolean.TRUE.equals(product.getActive()) || !Boolean.TRUE.equals(product.getApproved())) {
            throw new ApiException("Product unavailable", HttpStatus.BAD_REQUEST);
        }

        CartItem item = cartItemRepository.findByUserIdAndProductId(userId, request.getProductId())
                .orElse(CartItem.builder().user(user).product(product).quantity(0).build());

        item.setQuantity(request.getQuantity());
        cartItemRepository.save(item);
        return getCart(userId);
    }

    @Transactional
    public void remove(Long userId, Long productId) {
        cartItemRepository.findByUserIdAndProductId(userId, productId)
                .ifPresent(cartItemRepository::delete);
    }

    @Transactional
    public void clear(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }
}
