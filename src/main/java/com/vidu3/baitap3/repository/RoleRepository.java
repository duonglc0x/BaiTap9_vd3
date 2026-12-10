package com.vidu3.baitap3.repository;
import com.vidu3.baitap3.entity.*; import org.springframework.data.jpa.repository.*; import java.util.*;
public interface RoleRepository extends JpaRepository<Role,Long> { Optional<Role> findByName(String name); }
