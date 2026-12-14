package com.example.voting;
import jakarta.persistence.*;
@Entity @Table(name="user_accounts", uniqueConstraints=@UniqueConstraint(name="uk_user_email",columnNames="email"))
public class UserAccount {
    public enum Role { ADMIN, VOTER }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false,length=100) String name;
    @Column(nullable=false,length=254) String email;
    @Column(nullable=false,length=100) String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=12) Role role;
    protected UserAccount() {}
    UserAccount(String name,String email,String passwordHash,Role role) { this.name=name; this.email=email; this.passwordHash=passwordHash; this.role=role; }
}
