package br.com.alura.AluraFake.dto;

import java.io.Serializable;

import br.com.alura.AluraFake.model.User;
import br.com.alura.AluraFake.model.type.UserRole;

public class UserListItemDTO implements Serializable {

    private String name;
    private String email;
    private UserRole role;

    public UserListItemDTO(User user) {
        this.name = user.getName();
        this.email = user.getEmail();
        this.role = user.getRole();
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }

}
