package com.farmerisland.service;

import com.farmerisland.domain.entity.*;
import com.farmerisland.dto.common.PageResponse;
import com.farmerisland.dto.product.ProductDetailDto;
import com.farmerisland.dto.product.ProductRequest;
import com.farmerisland.dto.product.ProductSummaryDto;
import com.farmerisland.exception.ApiException;
import com.farmerisland.mapper.EntityMapper;
import com.farmerisland.repository.*;
import com.farmerisland.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final FarmerRepository farmerRepository;
    private final ProductImageRepository productImageRepository;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryDto> search(
            String search, Long categoryId, Long farmerId, BigDecimal minEco,
            Boolean featured, int page, int size, String sort) {

        Sort sorting = Sort.by(Sort.Direction.DESC, "ecoScore");
        if ("price_asc".equals(sort)) sorting = Sort.by(Sort.Direction.ASC, "price");
        if ("price_desc".equals(sort)) sorting = Sort.by(Sort.Direction.DESC, "price");
        if ("newest".equals(sort)) sorting = Sort.by(Sort.Direction.DESC, "createdAt");

        Pageable pageable = PageRequest.of(page, size, sorting);
        Page<Product> products = productRepository.searchPublic(
                search, categoryId, farmerId, minEco, featured, pageable);

        Page<ProductSummaryDto> dtoPage = products.map(mapper::toProductSummary);
        return PageResponse.of(dtoPage);
    }

    @Transactional(readOnly = true)
    public ProductDetailDto getBySlug(String slug) {
        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new ApiException("Product not found", HttpStatus.NOT_FOUND));
        product.getImages().size();
        product.getFarmer().getFarmName();
        if (product.getCategory() != null) product.getCategory().getSlug();
        return mapper.toProductDetail(product);
    }

    @Transactional
    public ProductDetailDto create(Long farmerId, ProductRequest request) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ApiException("Farmer not found", HttpStatus.NOT_FOUND));

        Product product = mapRequest(new Product(), request, farmer);
        product.setSlug(uniqueProductSlug(SlugUtil.toSlug(request.getNameEn())));
        product.setApproved(false);

        if (request.getPrimaryImageUrl() != null) {
            product.getImages().add(ProductImage.builder()
                    .product(product)
                    .url(request.getPrimaryImageUrl())
                    .isPrimary(true)
                    .sortOrder(0)
                    .build());
        }

        return mapper.toProductDetail(productRepository.save(product));
    }

    @Transactional
    public ProductDetailDto update(Long farmerId, Long productId, ProductRequest request) {
        Product product = getFarmerProduct(farmerId, productId);
        mapRequest(product, request, product.getFarmer());
        return mapper.toProductDetail(productRepository.save(product));
    }

    @Transactional
    public void delete(Long farmerId, Long productId) {
        Product product = getFarmerProduct(farmerId, productId);
        productRepository.delete(product);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryDto> getFarmerProducts(Long farmerId, int page, int size) {
        Page<Product> products = productRepository.findByFarmerId(farmerId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.of(products.map(mapper::toProductSummary));
    }

    @Transactional
    public ProductDetailDto approve(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ApiException("Product not found", HttpStatus.NOT_FOUND));
        product.setApproved(true);
        return mapper.toProductDetail(productRepository.save(product));
    }

    public List<ProductSummaryDto> getAllForAdmin() {
        return productRepository.findAll().stream().map(mapper::toProductSummary).toList();
    }

    private Product getFarmerProduct(Long farmerId, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ApiException("Product not found", HttpStatus.NOT_FOUND));
        if (!product.getFarmer().getId().equals(farmerId)) {
            throw new ApiException("Access denied", HttpStatus.FORBIDDEN);
        }
        return product;
    }

    private Product mapRequest(Product product, ProductRequest request, Farmer farmer) {
        product.setFarmer(farmer);
        product.setNameEn(request.getNameEn());
        product.setNameAz(request.getNameAz());
        product.setNameRu(request.getNameRu());
        product.setDescriptionEn(request.getDescriptionEn());
        product.setDescriptionAz(request.getDescriptionAz());
        product.setDescriptionRu(request.getDescriptionRu());
        product.setPrice(request.getPrice());
        product.setCurrency(request.getCurrency());
        product.setStockQuantity(request.getStockQuantity());
        product.setUnit(request.getUnit());
        product.setEcoScore(request.getEcoScore());
        product.setProductionMethod(request.getProductionMethod());
        product.setChemicalUsageInfo(request.getChemicalUsageInfo());
        product.setSustainabilityInfo(request.getSustainabilityInfo());
        product.setPackagingType(request.getPackagingType());
        product.setFarmOrigin(request.getFarmOrigin());
        product.setHarvestDate(request.getHarvestDate());
        product.setEcologyNotes(request.getEcologyNotes());
        if (request.getActive() != null) product.setActive(request.getActive());
        if (request.getFeatured() != null) product.setFeatured(request.getFeatured());

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ApiException("Category not found", HttpStatus.NOT_FOUND));
            product.setCategory(category);
        }
        return product;
    }

    private String uniqueProductSlug(String base) {
        String slug = base;
        int counter = 1;
        while (productRepository.findBySlug(slug).isPresent()) {
            slug = base + "-" + counter++;
        }
        return slug;
    }
}
