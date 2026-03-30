package com.techlearning.repository;

import com.techlearning.domains.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("SELECT c FROM Customer c JOIN c.contacts cc WHERE cc.type = :type AND cc.info = :email")
    List<Customer> findByType(@Param("type") String type,
                              @Param("email") String email);
}
