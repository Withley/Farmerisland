package com.farmerisland.mapper;

import com.farmerisland.domain.entity.*;
import com.farmerisland.domain.enums.RoleName;
import com.farmerisland.dto.cart.CartItemDto;
import com.farmerisland.dto.category.CategoryDto;
import com.farmerisland.dto.chat.ChatDto;
import com.farmerisland.dto.chat.MessageDto;
import com.farmerisland.dto.farmer.FarmerDto;
import com.farmerisland.dto.notification.NotificationDto;
import com.farmerisland.dto.order.OrderDto;
import com.farmerisland.dto.order.OrderItemDto;
import com.farmerisland.dto.product.*;
import com.farmerisland.dto.review.ReviewDto;
import com.farmerisland.dto.user.UserDto;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class EntityMapper {

    public UserDto toUserDto(User user) {
        Long farmerId = user.getFarmer() != null ? user.getFarmer().getId() : null;
        return UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phone(user.getPhone())
                .avatarUrl(user.getAvatarUrl())
                .locale(user.getLocale())
                .theme(user.getTheme())
                .roles(user.getRoles().stream().map(r -> r.getName().name()).collect(Collectors.toSet()))
                .farmerId(farmerId)
                .active(Boolean.TRUE.equals(user.getActive()))
                .banned(Boolean.TRUE.equals(user.getBanned()))
                .suspended(Boolean.TRUE.equals(user.getSuspended()))
                .build();
    }

    public CategoryDto toCategoryDto(Category c) {
        return CategoryDto.builder()
                .id(c.getId())
                .nameEn(c.getNameEn())
                .nameAz(c.getNameAz())
                .nameRu(c.getNameRu())
                .slug(c.getSlug())
                .icon(c.getIcon())
                .sortOrder(c.getSortOrder())
                .build();
    }

    public FarmerDto toFarmerDto(Farmer f) {
        return FarmerDto.builder()
                .id(f.getId())
                .userId(f.getUser().getId())
                .farmName(f.getFarmName())
                .slug(f.getSlug())
                .description(f.getDescription())
                .location(f.getLocation())
                .region(f.getRegion())
                .certified(f.getCertified())
                .approved(f.getApproved())
                .coverImageUrl(f.getCoverImageUrl())
                .ecoPractices(f.getEcoPractices())
                .sustainabilityScore(f.getSustainabilityScore())
                .ownerName(f.getUser().getFirstName() + " " + f.getUser().getLastName())
                .build();
    }

    public ProductSummaryDto toProductSummary(Product p) {
        String imageUrl = p.getImages().stream()
                .filter(img -> Boolean.TRUE.equals(img.getIsPrimary()))
                .findFirst()
                .map(ProductImage::getUrl)
                .orElse(p.getImages().isEmpty() ? null : p.getImages().get(0).getUrl());

        return ProductSummaryDto.builder()
                .id(p.getId())
                .slug(p.getSlug())
                .nameEn(p.getNameEn())
                .nameAz(p.getNameAz())
                .nameRu(p.getNameRu())
                .price(p.getPrice())
                .currency(p.getCurrency())
                .ecoScore(p.getEcoScore())
                .stockQuantity(p.getStockQuantity())
                .unit(p.getUnit())
                .featured(p.getFeatured())
                .primaryImageUrl(imageUrl)
                .farmerId(p.getFarmer().getId())
                .farmerName(p.getFarmer().getFarmName())
                .farmerSlug(p.getFarmer().getSlug())
                .categoryId(p.getCategory() != null ? p.getCategory().getId() : null)
                .categorySlug(p.getCategory() != null ? p.getCategory().getSlug() : null)
                .build();
    }

    public ProductDetailDto toProductDetail(Product p) {
        return ProductDetailDto.builder()
                .id(p.getId())
                .slug(p.getSlug())
                .nameEn(p.getNameEn())
                .nameAz(p.getNameAz())
                .nameRu(p.getNameRu())
                .descriptionEn(p.getDescriptionEn())
                .descriptionAz(p.getDescriptionAz())
                .descriptionRu(p.getDescriptionRu())
                .price(p.getPrice())
                .currency(p.getCurrency())
                .stockQuantity(p.getStockQuantity())
                .unit(p.getUnit())
                .ecoScore(p.getEcoScore())
                .productionMethod(p.getProductionMethod())
                .chemicalUsageInfo(p.getChemicalUsageInfo())
                .sustainabilityInfo(p.getSustainabilityInfo())
                .packagingType(p.getPackagingType())
                .farmOrigin(p.getFarmOrigin())
                .harvestDate(p.getHarvestDate())
                .ecologyNotes(p.getEcologyNotes())
                .active(p.getActive())
                .approved(p.getApproved())
                .featured(p.getFeatured())
                .farmer(toFarmerDto(p.getFarmer()))
                .category(p.getCategory() != null ? toCategoryDto(p.getCategory()) : null)
                .images(p.getImages().stream().map(this::toProductImageDto).collect(Collectors.toList()))
                .build();
    }

    public ProductImageDto toProductImageDto(ProductImage img) {
        return ProductImageDto.builder()
                .id(img.getId())
                .url(img.getUrl())
                .altText(img.getAltText())
                .isPrimary(img.getIsPrimary())
                .sortOrder(img.getSortOrder())
                .build();
    }

    public CartItemDto toCartItemDto(CartItem item) {
        return CartItemDto.builder()
                .id(item.getId())
                .quantity(item.getQuantity())
                .product(toProductSummary(item.getProduct()))
                .build();
    }

    public OrderDto toOrderDto(Order order) {
        return OrderDto.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .status(order.getStatus().name())
                .subtotal(order.getSubtotal())
                .shippingFee(order.getShippingFee())
                .total(order.getTotal())
                .shippingAddress(order.getShippingAddress())
                .notes(order.getNotes())
                .createdAt(order.getCreatedAt())
                .items(order.getItems().stream().map(this::toOrderItemDto).collect(Collectors.toList()))
                .build();
    }

    public OrderItemDto toOrderItemDto(OrderItem item) {
        return OrderItemDto.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getNameEn())
                .farmerId(item.getFarmer().getId())
                .farmerName(item.getFarmer().getFarmName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .totalPrice(item.getTotalPrice())
                .build();
    }

    public ReviewDto toReviewDto(Review r) {
        return ReviewDto.builder()
                .id(r.getId())
                .productId(r.getProduct().getId())
                .userId(r.getUser().getId())
                .userName(r.getUser().getFirstName() + " " + r.getUser().getLastName())
                .rating(r.getRating())
                .comment(r.getComment())
                .createdAt(r.getCreatedAt())
                .build();
    }

    public ChatDto toChatDto(Chat chat) {
        return ChatDto.builder()
                .id(chat.getId())
                .consumerId(chat.getConsumer().getId())
                .consumerName(chat.getConsumer().getFirstName() + " " + chat.getConsumer().getLastName())
                .farmerId(chat.getFarmer().getId())
                .farmerName(chat.getFarmer().getFarmName())
                .lastMessageAt(chat.getLastMessageAt())
                .createdAt(chat.getCreatedAt())
                .build();
    }

    public MessageDto toMessageDto(Message m) {
        return MessageDto.builder()
                .id(m.getId())
                .chatId(m.getChat().getId())
                .senderId(m.getSender().getId())
                .senderName(m.getSender().getFirstName() + " " + m.getSender().getLastName())
                .content(m.getContent())
                .readAt(m.getReadAt())
                .createdAt(m.getCreatedAt())
                .build();
    }

    public NotificationDto toNotificationDto(Notification n) {
        return NotificationDto.builder()
                .id(n.getId())
                .title(n.getTitle())
                .message(n.getMessage())
                .type(n.getType())
                .read(n.getReadFlag())
                .link(n.getLink())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
