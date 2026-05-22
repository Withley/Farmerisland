package com.farmerisland.repository;

import com.farmerisland.domain.entity.Role;
import com.farmerisland.domain.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
