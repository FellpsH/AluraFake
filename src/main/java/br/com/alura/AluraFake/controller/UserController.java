package br.com.alura.AluraFake.controller;

import br.com.alura.AluraFake.dto.NewUserDTO;
import br.com.alura.AluraFake.dto.UserListItemDTO;
import br.com.alura.AluraFake.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user")    
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/new")
    public ResponseEntity<Void> newStudent(@RequestBody @Valid NewUserDTO newUser) {
        return userService.createUser(newUser);
    }

    @GetMapping("/all")
    public List<UserListItemDTO> listAllUsers() {
        return userService.listAllUsers();
    }

}
