package com.adem.iam.service;

import com.adem.iam.model.request.UserLoginRequest;

import java.util.Map;

public interface AuthService {
    Map<String, String> signin(UserLoginRequest req);
}
