package com.farmerisland.service;

import com.farmerisland.domain.entity.Farmer;
import com.farmerisland.domain.entity.Role;
import com.farmerisland.domain.entity.User;
import com.farmerisland.domain.enums.RoleName;
import com.farmerisland.dto.auth.AuthRequest;
import com.farmerisland.dto.auth.AuthResponse;
import com.farmerisland.dto.auth.RegisterRequest;
import com.farmerisland.exception.ApiException;
import com.farmerisland.mapper.EntityMapper;
import com.farmerisland.repository.FarmerRepository;
import com.farmerisland.repository.RoleRepository;
import com.farmerisland.repository.UserRepository;
import com.farmerisland.security.JwtService;
import com.farmerisland.security.UserPrincipal;
import com.farmerisland.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final FarmerRepository farmerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final EntityMapper mapper;

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        farmerRepository.findByUserId(user.getId()).ifPresent(user::setFarmer);
        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ApiException("Email already registered", HttpStatus.CONFLICT);
        }

        RoleName roleName = request.getRole() != null ? request.getRole() : RoleName.ROLE_CONSUMER;
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ApiException("Role not found", HttpStatus.BAD_REQUEST));

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .locale(request.getLocale() != null ? request.getLocale() : "en")
                .roles(Set.of(role))
                .build();

        user = userRepository.save(user);

        if (roleName == RoleName.ROLE_FARMER) {
            String farmName = request.getFarmName() != null ? request.getFarmName() : request.getFirstName() + " Farm";
            Farmer farmer = Farmer.builder()
                    .user(user)
                    .farmName(farmName)
                    .slug(uniqueFarmerSlug(SlugUtil.toSlug(farmName)))
                    .approved(false)
                    .build();
            farmerRepository.save(farmer);
            user.setFarmer(farmer);
        }

        return buildAuthResponse(user);
    }

    public AuthResponse buildAuthResponse(User user) {
        String token = jwtService.generateToken(new UserPrincipal(user));
        return AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationMs())
                .user(mapper.toUserDto(user))
                .build();
    }

    private String uniqueFarmerSlug(String base) {
        String slug = base;
        int counter = 1;
        while (farmerRepository.findBySlug(slug).isPresent()) {
            slug = base + "-" + counter++;
        }
        return slug;
    }
}
