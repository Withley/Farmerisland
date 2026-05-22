package com.farmerisland.service;

import com.farmerisland.domain.entity.User;
import com.farmerisland.dto.common.PageResponse;
import com.farmerisland.dto.user.UpdateProfileRequest;
import com.farmerisland.dto.user.UserDto;
import com.farmerisland.exception.ApiException;
import com.farmerisland.mapper.EntityMapper;
import com.farmerisland.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final EntityMapper mapper;

    public UserDto getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        return mapper.toUserDto(user);
    }

    @Transactional
    public UserDto updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        if (request.getLocale() != null) user.setLocale(request.getLocale());
        if (request.getTheme() != null) user.setTheme(request.getTheme());
        if (request.getAvatarUrl() != null) user.setAvatarUrl(request.getAvatarUrl());

        return mapper.toUserDto(userRepository.save(user));
    }

    public PageResponse<UserDto> listUsers(String search, int page, int size) {
        Page<User> users = userRepository.search(search, PageRequest.of(page, size));
        return PageResponse.of(users.map(mapper::toUserDto));
    }

    @Transactional
    public UserDto suspend(Long userId, boolean suspend) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        user.setSuspended(suspend);
        return mapper.toUserDto(userRepository.save(user));
    }

    @Transactional
    public UserDto ban(Long userId, boolean ban) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        user.setBanned(ban);
        return mapper.toUserDto(userRepository.save(user));
    }
}
