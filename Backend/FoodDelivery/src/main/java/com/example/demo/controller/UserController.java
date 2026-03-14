package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.model.UserDto;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserService;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    

    public UserController(UserService userService, UserRepository userRepository, RoleRepository roleRepository ) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }
    @GetMapping
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
            .map(user -> new UserDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRoles().stream().map(Role::getRol).toList()
            ))
            .toList();
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<?> assignRole(@PathVariable Long id, @RequestParam String role) {
        userService.assignRoleToUser(id, role);
        return ResponseEntity.ok("Role assigned successfully");
    }

    @GetMapping(params = "role")
    public List<User> getUsersByRole(@RequestParam String role) {
        return userService.getUsersByRole(role);
    }
    
    @DeleteMapping("/{id}/role")
    public ResponseEntity<?> removeRole(@PathVariable Long id, @RequestParam String role) {
        userService.removeRoleFromUser(id, role);
        return ResponseEntity.ok("Role removed successfully");
    }
    @GetMapping("/delivery-persons")
    public List<UserDto> getDeliveryPersons() {
        Role deliveryRole = roleRepository.findByRol("DELIVERY")
        		.orElseThrow(() -> new RuntimeException("Delivery role not found"));
        // adjust if your Role entity uses `name` instead of `rol`
        
        return userRepository.findByRoleName("DELIVERY").stream()
            .map(user -> new UserDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRoles().stream().map(Role::getRol).toList()
            ))
            .toList();
    }


}

