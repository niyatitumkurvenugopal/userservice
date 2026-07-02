package com.project.userservice.models;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity
public class User extends BaseModel{
    private String name;
    private String email;
    private String hashPassword;
    @ManyToMany(fetch = FetchType.EAGER)
    private List<Role> role;
//    private Boolean emailVerified;

}
