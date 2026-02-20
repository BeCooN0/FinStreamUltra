package org.example.finstreamultra.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.example.finstreamultra.entity.enums.UserRole;

@Entity
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String userName;
    private String password;
    private String email;
    private UserRole userRole;
    @ManyToOne
    private Tenant tenant;
}
