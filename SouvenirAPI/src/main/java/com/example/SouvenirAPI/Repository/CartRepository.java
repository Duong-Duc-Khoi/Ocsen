package com.example.SouvenirAPI.Repository;

import com.example.SouvenirAPI.Models.Cart;
import com.example.SouvenirAPI.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUser(User user);

    @Query("SELECT c FROM Cart c WHERE c.user.id = :userId")
    Optional<Cart> getCartByUserId(Long userId);
    Optional<Cart> findByUserId(Long userId);
}
