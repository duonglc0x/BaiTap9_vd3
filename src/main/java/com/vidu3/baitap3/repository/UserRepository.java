package com.vidu3.baitap3.repository;
import com.vidu3.baitap3.entity.*; import org.springframework.data.jpa.repository.*; import java.util.*;
import org.springframework.data.domain.*; import org.springframework.data.repository.query.Param;
public interface UserRepository extends JpaRepository<User,Long> {
 Optional<User> findByUsername(String username); Optional<User> findByEmail(String email);
 boolean existsByUsername(String username); boolean existsByEmail(String email);
 @Query("select u from User u where lower(u.username) like lower(concat('%',:q,'%')) or lower(u.email) like lower(concat('%',:q,'%')) or lower(u.fullName) like lower(concat('%',:q,'%'))") Page<User> search(@Param("q") String q, Pageable pageable);
}
