package com.mst.alerthub.user.repository;

import com.mst.alerthub.user.entity.Role;
import com.mst.alerthub.user.entity.User;
import com.mst.alerthub.user.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    boolean existsByUserAndRole(User user, Role role);

    List<UserRole> findByUser(User user);

    void deleteByUserAndRole(User user, Role role);
    void deleteByUser(User user);


}
