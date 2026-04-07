package com.hotelbook.repository;

import com.hotelbook.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    /**
     * Найти пользователя по email
     * @param email - email для поиска
     */
    Optional<User> findByEmailIgnoreCase(String email);

    /**
     * Проверить существует ли пользователь с таким email
     * @param email - email для проверки
     */
    boolean existsByEmailIgnoreCase(String email);
}
