package com.adem.iam.repository;

import com.adem.iam.model.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository  extends JpaRepository<UserEntity,Long> {
    UserEntity findByUsernameOrEmailAndActiveIsTrue(String username, String email);
}
