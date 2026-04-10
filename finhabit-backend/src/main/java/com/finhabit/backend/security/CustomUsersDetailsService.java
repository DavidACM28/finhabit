package com.finhabit.backend.security;

import com.finhabit.backend.entities.Role;
import com.finhabit.backend.entities.User;
import com.finhabit.backend.enums.UserStatus;
import com.finhabit.backend.repositories.UserRepository;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUsersDetailsService implements UserDetailsService {

    private final UserRepository usuarioRepository;

    public CustomUsersDetailsService(UserRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Collection<GrantedAuthority> mapAuthorities(List<Role> roles) {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority(role.getName().name()))
                .collect(Collectors.toList());
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        User usuario = usuarioRepository.findByUsernameOrEmail(username, username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        List<Role> roles = new ArrayList<>(usuario.getRoles());

        boolean enabled = usuario.isEnabled() && usuario.getStatus() == UserStatus.ACTIVE;
        boolean accountNonLocked = usuario.getStatus() != UserStatus.SUSPENDED;
        boolean accountNonExpired = usuario.getStatus() != UserStatus.DELETED;
        boolean credentialsNonExpired = usuario.getStatus() != UserStatus.DELETED;

        return org.springframework.security.core.userdetails.User.withUsername(usuario.getUsername())
                .password(usuario.getPasswordHash())
                .authorities(mapAuthorities(roles))
                .disabled(!enabled)
                .accountLocked(!accountNonLocked)
                .accountExpired(!accountNonExpired)
                .credentialsExpired(!credentialsNonExpired)
                .build();
    }
}
