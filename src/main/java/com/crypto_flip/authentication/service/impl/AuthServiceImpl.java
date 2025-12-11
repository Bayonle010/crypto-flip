package com.crypto_flip.authentication.service.impl;

import com.crypto_flip.authentication.dto.AuthResponse;
import com.crypto_flip.authentication.dto.RefreshTokenRequest;
import com.crypto_flip.authentication.dto.SignInRequest;
import com.crypto_flip.authentication.dto.SignUpRequest;
import com.crypto_flip.authentication.service.AuthService;
import com.crypto_flip.authentication.token.service.TokenService;
import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.core.GenericResponse.ResponseUtil;
import com.crypto_flip.core.exception.InvalidCredentialException;
import com.crypto_flip.core.exception.ResourceNotFoundException;
import com.crypto_flip.core.security.JwtUtil;
import com.crypto_flip.core.util.NumberUtils;
import com.crypto_flip.crypto.service.CryptoService;
import com.crypto_flip.role.Role;
import com.crypto_flip.role.RoleRepository;
import com.crypto_flip.user.dto.Request.user.SignUpOtpRequest;
import com.crypto_flip.user.dto.response.user.UserDetailsResponse;
import com.crypto_flip.user.entity.User;
import com.crypto_flip.user.enums.UserType;
import com.crypto_flip.user.repositories.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashSet;
import java.util.Optional;

@Service
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final CryptoService cryptoService;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final SignUpVerification signUpVerification;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    public AuthServiceImpl(
            CryptoService cryptoService,
            UserRepository userRepository,
            JwtUtil jwtUtil,
            AuthenticationManager authenticationManager,
            TokenService tokenService,
            SignUpVerification signUpVerification,
            PasswordEncoder passwordEncoder,
            RoleRepository roleRepository
    ) {
        this.cryptoService = cryptoService;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.signUpVerification = signUpVerification;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
    }

    @Transactional
    @Override
    public ResponseEntity<ApiResponse> registerUser(SignUpRequest request) {
        String formatedEmailFromRequest = request.getEmail().toLowerCase().trim();
        String formattedFirstname = StringUtils.capitalize(request.getFirstname().trim().toLowerCase());
        String formattedLastname = StringUtils.capitalize(request.getLastname().trim().toLowerCase());


        if (userRepository.existsByEmail(formatedEmailFromRequest)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ResponseUtil.error(99, "user already exist", null, null));
        }

        if (userRepository.existsByUsername(request.getUsername().trim())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ResponseUtil.error(99, "username is taken", null, null));
        }


        // Encode password
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        // Create new user
        User newUser = User.builder()
                .firstname(formattedFirstname)
                .lastname(formattedLastname)
                .email(formatedEmailFromRequest)
                .username(request.getUsername().trim())
                .phoneNumber(NumberUtils.normalizePhoneNumber(request.getPhoneNumber()))
                .password(encodedPassword)
                .userType(UserType.USER)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .isAccountNonExpired(true)
                .isAccountNonLocked(true)
                .isCredentialsNonExpired(true)
                .isEnabled(true)
                .build();

        // Initialize roles if null
        if (newUser.getRoles() == null) {
            newUser.setRoles(new HashSet<>());
        }

        Optional<Role> userRole = roleRepository.findByAuthority("ROLE_USER");
        userRole.ifPresent(role -> newUser.getRoles().add(role));

        // Save user to database
        log.info("Saving new user: {}", newUser);
        User savedUser = userRepository.save(newUser);

        log.info("User registered successfully with ID: {}", savedUser.getId());



        // Outbox 'UserSignedUp' event for rewards init

        SignUpOtpRequest signUpOtpRequest = SignUpOtpRequest.builder()
                .email(newUser.getEmail())
                .build();

        return signUpVerification.generateSignUpOtp(signUpOtpRequest);
    }

    @Override
    public ResponseEntity<ApiResponse> authenticateUser(SignInRequest signInRequest) {
        final String email = signInRequest.getEmail().toLowerCase().trim();
        final String password = signInRequest.getPassword();

        // 1) Authenticate: any bad email/password -> 400
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ResponseUtil.error(99, "invalid email or password", null, null));
        }

        // 2) Fetch user AFTER successful auth
        final User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ResponseUtil.error(99, "invalid email or password", null, null));
        }

        if (!UserType.USER.equals(user.getUserType())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ResponseUtil.error(99, "Access denied", null, null));
        }

        // 3) Business rules
        if (!user.isVerified()) {
            signUpVerification.generateSignUpOtp(SignUpOtpRequest.builder().email(email).build());
            UserDetailsResponse userInfo = UserDetailsResponse.convertUserEntityToUserDto(user);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(ResponseUtil.success(0, String.format("OTP sent to %s ", email), userInfo, null));
        }

        // 4) Generate tokens & persist refresh
        final String accessToken = jwtUtil.generateAccessTokenForUser(user);
        final String refreshToken = jwtUtil.generateRefreshTokenForUser(user);
        tokenService.saveRefreshToken(user, refreshToken);

        final UserDetailsResponse userInfo = UserDetailsResponse.convertUserEntityToUserDto(user);

        final AuthResponse payload = AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userDetailsResponse(userInfo)
                .build();

        return ResponseEntity.ok(ResponseUtil.success(0, "success", payload, null));
    }

    @Override
    public ResponseEntity<ApiResponse> refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        // Decode with RSA-based JwtDecoder
        Jwt jwt = jwtUtil.decodeJwt(refreshToken); // validates signature & expiry
        String email = jwt.getSubject();

        log.info("email decoded from refresh jwt {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Validate against DB (throws if invalid)
        tokenService.isRefreshTokenValid(refreshToken, user);

        // Generate new access token
        String accessToken = jwtUtil.generateAccessTokenForUser(user);

        AuthResponse authResponse = AuthResponse.builder()
                .accessToken(accessToken)
                .build();

        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseUtil.success(0, "success", authResponse, null));
    }

    @Override
    public void logout(HttpServletRequest request) {
        final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new InvalidCredentialException("Authorization header missing");
        }

        String token = authHeader.substring(7); // Remove "Bearer "
        Jwt decodedJwt = jwtUtil.decodeJwt(token);

        String email = decodedJwt.getSubject(); // user email

        log.info("decoded user email from access token: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialException("invalid token : user with the passed token not found"));

        //  bump sessionVersion to invalidate all existing tokens
        long currentVersion = user.getSessionVersion();
        user.setSessionVersion(currentVersion + 1);
        userRepository.save(user);

        tokenService.revokeAllUserTokens(user);
    }

    @Override
    public ResponseEntity<ApiResponse> authenticateAdmin(SignInRequest signInRequest) {
        final String email = signInRequest.getEmail().toLowerCase().trim();
        final String password = signInRequest.getPassword();

        // 1) Authenticate
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ResponseUtil.error(99, "invalid email or password", null, null));
        }

        // 2) Load user AFTER successful auth
        final User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ResponseUtil.error(99, "invalid email or password", null, null));
        }

        // 3) Business checks
        if (!user.isVerified()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ResponseUtil.error(99, "email verification is required", null, null));
        }

        if (!UserType.ADMIN.equals(user.getUserType())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ResponseUtil.error(99, "Access denied", null, null));
        }

        // 4) Generate tokens & persist refresh
        final String accessToken = jwtUtil.generateAccessTokenForAdmin(user);
        final String refreshToken = jwtUtil.generateRefreshTokenForAdmin(user);
        tokenService.saveRefreshToken(user, refreshToken);

        final UserDetailsResponse userInfo = UserDetailsResponse.convertUserEntityToUserDto(user);
        final AuthResponse payload = AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userDetailsResponse(userInfo)
                .build();

        return ResponseEntity.ok(ResponseUtil.success(0, "success", payload, null));
    }

    @Override
    public ResponseEntity<ApiResponse> refreshTokenForAdmin(RefreshTokenRequest refreshTokenRequest) {
        String refreshToken = refreshTokenRequest.getRefreshToken();

        Jwt jwt = jwtUtil.decodeJwt(refreshToken); // validates structure, signature, expiry
        String email = jwt.getSubject();

        log.info("email decoded from admin refresh jwt {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Validate against DB (throws if invalid)
        tokenService.isRefreshTokenValid(refreshToken, user);

        // Generate new access token
        String accessToken = jwtUtil.generateAccessTokenForAdmin(user);

        AuthResponse authResponse = AuthResponse.builder()
                .accessToken(accessToken)
                .build();

        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseUtil.success(0, "success", authResponse, null));
    }

}