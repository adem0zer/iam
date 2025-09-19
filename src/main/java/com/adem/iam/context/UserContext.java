package com.adem.iam.context;

import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import java.util.List;

@Getter
@Setter
@Component
@RequestScope
public class UserContext {
    private String username;
    private String email;
    private List<String> roles;
}
