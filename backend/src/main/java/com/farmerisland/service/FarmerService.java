package com.farmerisland.service;

import com.farmerisland.domain.entity.Farmer;
import com.farmerisland.dto.common.PageResponse;
import com.farmerisland.dto.farmer.FarmerDto;
import com.farmerisland.dto.farmer.FarmerUpdateRequest;
import com.farmerisland.exception.ApiException;
import com.farmerisland.mapper.EntityMapper;
import com.farmerisland.repository.FarmerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FarmerService {

    private final FarmerRepository farmerRepository;
    private final EntityMapper mapper;

    public PageResponse<FarmerDto> list(String search, int page, int size) {
        Page<Farmer> farmers = farmerRepository.searchApproved(search, PageRequest.of(page, size));
        return PageResponse.of(farmers.map(mapper::toFarmerDto));
    }

    public FarmerDto getBySlug(String slug) {
        Farmer farmer = farmerRepository.findBySlug(slug)
                .orElseThrow(() -> new ApiException("Farmer not found", HttpStatus.NOT_FOUND));
        return mapper.toFarmerDto(farmer);
    }

    @Transactional
    public FarmerDto updateProfile(Long userId, FarmerUpdateRequest request) {
        Farmer farmer = farmerRepository.findByUserId(userId)
                .orElseThrow(() -> new ApiException("Farmer profile not found", HttpStatus.NOT_FOUND));

        if (request.getFarmName() != null) farmer.setFarmName(request.getFarmName());
        if (request.getDescription() != null) farmer.setDescription(request.getDescription());
        if (request.getLocation() != null) farmer.setLocation(request.getLocation());
        if (request.getRegion() != null) farmer.setRegion(request.getRegion());
        if (request.getCoverImageUrl() != null) farmer.setCoverImageUrl(request.getCoverImageUrl());
        if (request.getEcoPractices() != null) farmer.setEcoPractices(request.getEcoPractices());
        if (request.getSustainabilityScore() != null) farmer.setSustainabilityScore(request.getSustainabilityScore());

        return mapper.toFarmerDto(farmerRepository.save(farmer));
    }

    @Transactional
    public FarmerDto approve(Long farmerId) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ApiException("Farmer not found", HttpStatus.NOT_FOUND));
        farmer.setApproved(true);
        return mapper.toFarmerDto(farmerRepository.save(farmer));
    }
}
