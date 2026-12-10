package com.vidu3.baitap3.repository;
import com.vidu3.baitap3.entity.*; import org.springframework.data.jpa.repository.*; import java.util.*;
public interface OtpTokenRepository extends JpaRepository<OtpToken,Long> { Optional<OtpToken> findTopByEmailAndTypeAndUsedFalseOrderByCreatedAtDesc(String email,String type); void deleteByEmailAndType(String email,String type); }
