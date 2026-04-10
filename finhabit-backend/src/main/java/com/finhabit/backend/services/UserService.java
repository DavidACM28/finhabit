package com.finhabit.backend.services;

import com.finhabit.backend.dtos.AuthResponseDTO;
import com.finhabit.backend.dtos.LoginRequestDTO;
import com.finhabit.backend.dtos.RegisterRequestDTO;
import com.finhabit.backend.dtos.UserSummaryDTO;
import com.finhabit.backend.entities.Role;
import com.finhabit.backend.entities.User;
import com.finhabit.backend.entities.UserSettings;
import com.finhabit.backend.enums.RoleName;
import com.finhabit.backend.enums.UserStatus;
import com.finhabit.backend.exceptions.BadRequestException;
import com.finhabit.backend.exceptions.ResourceConflictException;
import com.finhabit.backend.exceptions.ResourceNotFoundException;
import com.finhabit.backend.repositories.RoleRepository;
import com.finhabit.backend.repositories.UserRepository;
import com.finhabit.backend.security.CustomUsersDetailsService;
import com.finhabit.backend.security.JwtGenerador;
import jakarta.transaction.Transactional;
import java.time.DayOfWeek;
import java.util.LinkedHashSet;
import java.util.Set;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtGenerador jwtGenerador;
    private final CustomUsersDetailsService customUsersDetailsService;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtGenerador jwtGenerador,
                       CustomUsersDetailsService customUsersDetailsService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtGenerador = jwtGenerador;
        this.customUsersDetailsService = customUsersDetailsService;
    }

    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        String normalizedUsername = request.username().trim();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ResourceConflictException("El email ya esta registrado");
        }

        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new ResourceConflictException("El username ya esta registrado");
        }

        Role roleUser = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseGet(this::createDefaultUserRole);

        User user = new User();
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(normalizedEmail);
        user.setUsername(normalizedUsername);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setStatus(UserStatus.ACTIVE);
        user.setEnabled(true);
        user.getRoles().add(roleUser);

        UserSettings settings = new UserSettings();
        settings.setBaseCurrency("PEN");
        settings.setLanguage("es");
        settings.setTimeZone("America/Lima");
        settings.setWeekStartDay(DayOfWeek.MONDAY);
        settings.setNotificationsEnabled(false);
        settings.setDarkModeEnabled(false);
        user.setUserSettings(settings);

        User savedUser = userRepository.save(user);
        UserDetails userDetails = customUsersDetailsService.loadUserByUsername(savedUser.getUsername());
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );

        return buildAuthResponse(savedUser, jwtGenerador.generarToken(authentication));
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.usernameOrEmail().trim(),
                            request.password()
                    )
            );

            User user = userRepository.findByUsername(authentication.getName())
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

            return buildAuthResponse(user, jwtGenerador.generarToken(authentication));
        } catch (DisabledException | LockedException ex) {
            throw new BadRequestException("El usuario no puede iniciar sesión en este momento");
        } catch (BadCredentialsException ex) {
            throw new BadCredentialsException("Credenciales invalidas");
        }
    }

    private Role createDefaultUserRole() {
        Role role = new Role();
        role.setName(RoleName.ROLE_USER);
        return roleRepository.save(role);
    }

    private AuthResponseDTO buildAuthResponse(User user, String token) {
        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));

        return new AuthResponseDTO(
                token,
                "Bearer",
                new UserSummaryDTO(
                        user.getId(),
                        user.getUuid(),
                        user.getFirstName(),
                        user.getLastName(),
                        user.getEmail(),
                        user.getUsername(),
                        user.getStatus().name(),
                        user.isEnabled(),
                        roles,
                        user.getCreatedAt(),
                        user.getUpdatedAt()
                )
        );
    }
}
