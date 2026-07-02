package com.project.userservice.security.models;


import com.project.userservice.models.Role;
import org.springframework.security.core.GrantedAuthority;
import tools.jackson.databind.annotation.JsonDeserialize;

@JsonDeserialize
public class CustomGrantedAuthority implements GrantedAuthority {
//    private Role role;
    private String authority;

    public CustomGrantedAuthority() {}


    public CustomGrantedAuthority(Role role) {
//        this.role = role;
        this.authority = role.getName();
    }

    @Override
    public String getAuthority() {
//        return role.getName();
        return authority;
    }
}

