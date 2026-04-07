package com.example.gombules.dao.repository;

import com.example.gombules.dao.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

//avtomatik crud

public interface UserRepository extends JpaRepository<User, Long> {
}
