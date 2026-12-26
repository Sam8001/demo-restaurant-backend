package com.example.demo_restaurant.repository;

import com.example.demo_restaurant.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByTelNo(String telNo);

    @Modifying
    @Query(value = """
            INSERT INTO customers (name, tel_no) VALUES (:name, :phone)
            ON CONFLICT (tel_no) DO NOTHING
            """, nativeQuery = true)
    void insertIfAbsent(@Param("name") String name, @Param("phone") String phone);
}
