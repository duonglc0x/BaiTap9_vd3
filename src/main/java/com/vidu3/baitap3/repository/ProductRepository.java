package com.vidu3.baitap3.repository;
import com.vidu3.baitap3.entity.*; import org.springframework.data.jpa.repository.*; import java.util.*;
import org.springframework.data.domain.*; import org.springframework.data.repository.query.Param;
public interface ProductRepository extends JpaRepository<Product,Long> {
 @Query(value="select p from Product p join fetch p.user where lower(p.name) like lower(concat('%',:q,'%')) or lower(coalesce(p.description,'')) like lower(concat('%',:q,'%'))",countQuery="select count(p) from Product p where lower(p.name) like lower(concat('%',:q,'%')) or lower(coalesce(p.description,'')) like lower(concat('%',:q,'%'))") Page<Product> search(@Param("q") String q,Pageable pageable);
 long countByUserId(Long id); List<Product> findByUserId(Long id);
}
