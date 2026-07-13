package com.dnag4.app.starter.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dnag4.app.starter.model.Role;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {
    List<Role> findAllByOrderById();
}
