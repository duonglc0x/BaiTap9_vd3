package com.vidu3.baitap3.entity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Nationalized;
import java.util.*;
@Entity @Table(name="users") @Getter @Setter @NoArgsConstructor
public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=50) private String username;
 @Column(nullable=false,unique=true,length=150) private String email;
 @Column(nullable=false) private String password;
 @Nationalized @Column(nullable=false,length=200) private String fullName;
 @Column(nullable=false) private boolean enabled;
 @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="role_id") private Role role;
 @OneToMany(mappedBy="user") private List<Product> products=new ArrayList<>();
}
