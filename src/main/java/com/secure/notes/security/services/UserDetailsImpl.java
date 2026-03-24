package com.secure.notes.security.services;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.secure.notes.models.User;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

@NoArgsConstructor
@Data
public class UserDetailsImpl implements UserDetails {

    private Long id;
    private String username;
    private String email;

    @JsonIgnore
    private String password;

    private boolean is2faEnabled;

    private Collection<? extends GrantedAuthority> authorities;

    public UserDetailsImpl(Long id, String username, String email, String password,
                           Collection<? extends GrantedAuthority> authorities,
                           boolean is2faEnabled) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.authorities = authorities;
        this.is2faEnabled = is2faEnabled;
    }

    // 🔥 Build method converts Role → GrantedAuthority
    public static UserDetailsImpl build(User user) {
        GrantedAuthority authority =
                new SimpleGrantedAuthority(user.getRole().getRoleName().name());

        System.out.println("Building UserDetails for username: " + user.getUserName());
        System.out.println("Password from DB: " + user.getPassword());
        System.out.println("Role: " + authority.getAuthority());

        return new UserDetailsImpl(
                user.getUserId().longValue(),
                user.getUserName(),
                user.getEmail(),
                user.getPassword(),
                List.of(authority),
                user.isTwoFactorEnabled()
        );
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() { return password; }

    @Override
    public String getUsername() { return username; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserDetailsImpl)) return false;
        return Objects.equals(id, ((UserDetailsImpl) o).id);
    }
}