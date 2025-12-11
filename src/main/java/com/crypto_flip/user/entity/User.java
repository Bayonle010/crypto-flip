    package com.crypto_flip.user.entity;

    import com.crypto_flip.role.Role;
    import com.crypto_flip.user.enums.UserType;
    import jakarta.persistence.*;
    import lombok.*;
    import org.hibernate.annotations.ColumnDefault;
    import org.hibernate.annotations.CreationTimestamp;
    import org.hibernate.annotations.UpdateTimestamp;
    import org.springframework.security.core.GrantedAuthority;
    import org.springframework.security.core.userdetails.UserDetails;

    import java.time.Instant;
    import java.util.*;

    @Builder
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Table(name = "users")
    @Entity
    public class User  implements UserDetails {
        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        @Column(name = "user_id")
        private UUID id;

        @Column(name = "firstname", nullable = false)
        private String firstname;

        @Column(name = "lastname", nullable = false)
        private String lastname;

        @Column(name = "email", unique = true, nullable = false)
        private String email;

        @Column( name = "username", unique = true, nullable = false)
        private String username;

        @Column(name = "phone_number", nullable = false)
        @ColumnDefault("''")
        private String phoneNumber;

        @Column(name = "password", nullable = false)
        private String password;

        @CreationTimestamp
        private Instant createdAt;

        @UpdateTimestamp
        private Instant updatedAt;

        private boolean isAccountNonExpired;

        private boolean isAccountNonLocked;

        private boolean isCredentialsNonExpired;

        private boolean isEnabled;

        @Column(name = "isVerified",  nullable = false)
        private boolean isVerified;

        //Biometric authentication(Face ID)
        private String faceIdToken;

        @Column(name = "is_wallet_created")
        private boolean isWalletCreated = false;


//        @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
//        private Set<Oauth2AuthenticatonProvider> oauth2AuthenticatonProviders = new HashSet<>();



        @ManyToMany(fetch = FetchType.EAGER)
        @JoinTable(
                name = "user_roles",
                joinColumns = @JoinColumn(name = "user_id"),
                inverseJoinColumns = @JoinColumn(name = "role_id")
        )
        private Set<Role> roles = new HashSet<>();


        @Enumerated(EnumType.STRING)
        @Column(name = "user_type")
        private UserType userType;

        @Column(name = "avatar")
        @ColumnDefault("''")
        private String avatar;

        @Column(name = "date_of_birth")
        @ColumnDefault("NULL")
        private Instant dateOfBirth;

        @Column(name = "encrypted_bvn")
        private String encryptedBvn;

        @Column(name = "is_bvn_verified")
        @ColumnDefault("false")
        private boolean isBvnVerified;

        @Column(name = "bvn_verified_at")
        private Instant bvn_verified_at;

        @Column(name = "pin_hash")
        @ColumnDefault("''")
        private String pinHash;

        @Column(name = "pin_created")
        private boolean pinCreated = false;

        @Column(name = "session_version", nullable = false)
        private long sessionVersion = 0L;

//        @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
//        private List<VirtualAccount> virtualAccounts;

        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
            return roles;
        }

        @Override
        public String getPassword() {
            return password;
        }


        @Override
        public boolean isAccountNonExpired() {
            return true;
        }

        @Override
        public boolean isAccountNonLocked() {
            return true;
        }

        @Override
        public boolean isCredentialsNonExpired() {
            return true;
        }

        @Override
        public boolean isEnabled() {
            return true;
        }


        public boolean isAdmin() {
            return this.roles.stream()
                    .anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN"));
        }


        public boolean isUser() {
            return this.roles.stream()
                    .anyMatch(role -> role.getAuthority().equals("ROLE_USER"));
        }


    }
