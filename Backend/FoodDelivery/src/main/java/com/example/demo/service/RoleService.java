package com.example.demo.service;

import org.springframework.stereotype.Service;

import com.example.demo.model.Role;
import com.example.demo.repository.RoleRepository;

import java.util.Optional;

@Service
public class RoleService {

    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public Optional<Role> findByName(String rol) {
        return roleRepository.findByRol(rol);
    }

    public Role createRole(String rol) {
        Role role = new Role();
        role.setRol(rol);
        return roleRepository.save(role);
    }
}
