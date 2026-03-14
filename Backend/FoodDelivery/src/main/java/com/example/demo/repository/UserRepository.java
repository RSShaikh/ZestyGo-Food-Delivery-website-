package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.User;


public interface UserRepository extends JpaRepository<User, Long> {
	
	Optional<User> findByEmail(String email);
	boolean existsByEmail(String email);
	
//	List<User> findByRoles(Role role);
	@Query("SELECT u FROM User u JOIN u.roles r WHERE r.rol = :roleName")
	List<User> findByRoleName(@Param("roleName") String roleName);


}
