
package com.mst.alerthub.user.repository;

import java.util.Optional;

import com.mst.alerthub.common.model.Permission;
import com.mst.alerthub.user.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {

    boolean existsByRole(Permission role);

    Optional<Role> findByRole(Permission role);
}
