package br.com.alura.AluraFake.model;

import br.com.alura.AluraFake.util.PasswordGeneration;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import br.com.alura.AluraFake.model.type.UserRole;


import java.time.LocalDateTime;

@Entity
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDateTime createdAt = LocalDateTime.now();
    private String name;
    @Enumerated(EnumType.STRING)
    private UserRole role;
    private String email;
    // Por questões didáticas, a senha será armazenada em texto plano.
    private String password;

    @Deprecated
    public User() {}

    public User(String name, String email, UserRole role, String password) {
        this.name = name;
        this.role = role;
        this.email = email;
        this.password = password;
    }

    public User(String name, String email, UserRole role) {
        this(name, email, role, PasswordGeneration.generatePassword());
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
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

    public boolean isInstructor() {
        return UserRole.INSTRUCTOR.equals(this.role);
    }

    public String getPassword() {
        return password;
    }
}
