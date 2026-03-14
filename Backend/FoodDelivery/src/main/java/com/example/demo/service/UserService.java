	package com.example.demo.service;
	
	import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
	
	@Service
	public class UserService {
	
	    private final UserRepository userRepository;
	    private final RoleRepository roleRepository;
	
	    public UserService(UserRepository userRepository,
	                       RoleRepository roleRepository) {
	        this.userRepository = userRepository;
	        this.roleRepository = roleRepository;
	    }
	
	    public Optional<User> findByEmail(String email) {
	        return userRepository.findByEmail(email);
	    }
	
	    public boolean existsByEmail(String email) {
	        return userRepository.existsByEmail(email);
	    }
	
	    public User registerUser(String fullName, String email, String password, String phone) {
	        // Always fetch USER role from DB
	        Role userRole = roleRepository.findByRol("USER")
	                .orElseThrow(() -> new RuntimeException("Role USER not found. Seed roles first!"));
	
	        User user = new User();
	        user.setFullName(fullName);
	        user.setEmail(email);
	        user.setPassword(password); // later: encode with BCrypt
	        user.setPhone(phone);
	        user.setRoles(Set.of(userRole)); // auto-assign USER role
	
	        return userRepository.save(user);
	    }
	    
	    public void assignRoleToUser(Long userId, String roleName) {
	        User user = userRepository.findById(userId)
	                      .orElseThrow(() -> new RuntimeException("User not found"));
	        Role role = roleRepository.findByRol(roleName)
	                      .orElseThrow(() -> new RuntimeException("Role not found"));

	        user.getRoles().add(role); // add new role
	        userRepository.save(user);
	    }
	    
	    public List<User> getUsersByRole(String roleName) {
	    	Role role = roleRepository.findByRol(roleName) 
	    			.orElseThrow(() -> new RuntimeException("Role not found: " + roleName)); 
	    	return userRepository.findByRoleName("DELIVERY"); 
	    	}
	    
	    public void removeRoleFromUser(Long userId, String roleName) {
		    User user = userRepository.findById(userId)
		                  .orElseThrow(() -> new RuntimeException("User not found"));
		    Role role = roleRepository.findByRol(roleName)
		                  .orElseThrow(() -> new RuntimeException("Role not found"));

		    user.getRoles().remove(role); // remove role
		    userRepository.save(user);
		}

	
	}
	
	

	
