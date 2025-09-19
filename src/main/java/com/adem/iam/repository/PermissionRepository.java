package com.adem.iam.repository;

import com.adem.iam.model.entity.PermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PermissionRepository extends JpaRepository<PermissionEntity, Long> {

    @Query("""
            select p from PermissionEntity p
            join RolePermissionEntity rp on rp.permissionId = p.id
            join UserRoleEntity ur on ur.roleId = rp.roleId
            where ur.userId = :userId
           """)
    List<PermissionEntity> findByUserId(Long userId);
}
