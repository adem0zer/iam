package com.adem.iam.model.request;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode
public class UserLoginRequest {

    private String username;
    private String password;
}
