package com.adem.iam.service.impl;

import com.adem.iam.model.entity.PermissionEntity;
import com.adem.iam.model.entity.UserEntity;
import com.adem.iam.model.request.UserLoginRequest;
import com.adem.iam.repository.PermissionRepository;
import com.adem.iam.repository.UserRepository;
import com.adem.iam.service.AuthService;
import com.adem.iam.helper.JwtHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtHelper jwtHelper;

    @Override
    public Map<String, String> signin(UserLoginRequest req) {
        UserEntity userEntity = userRepository
                .findByUsernameOrEmailAndActiveIsTrue(req.getUsername(), req.getUsername());
        if (Objects.isNull(userEntity)) {
            return Map.of();
        }

        if (!passwordEncoder.matches(req.getPassword(), userEntity.getPassword())) {
            return Map.of();
        }

        List<PermissionEntity> permissionEntityList = permissionRepository.findByUserId(userEntity.getId());
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", userEntity.getUsername());
        claims.put("email", userEntity.getEmail());
        claims.put("roles", permissionEntityList.stream().map(PermissionEntity::getPermissionName).collect(Collectors.toList()));

        String token = jwtHelper.generateToken(claims, userEntity.getUsername());

        return Map.of("token", token);
    }
}
