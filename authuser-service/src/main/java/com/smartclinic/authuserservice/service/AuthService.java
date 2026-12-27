package com.smartclinic.authuserservice.service;

import com.smartclinic.authuserservice.dto.*;
import com.smartclinic.authuserservice.exception.ForbiddenException;
import com.smartclinic.authuserservice.model.*;
import com.smartclinic.authuserservice.repository.*;
import com.smartclinic.authuserservice.util.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleSequenceRepository sequences;
    private final PasswordEncoder passwordEncoder;
    private final String doctorCode;
    private final String staffCode;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, RoleSequenceRepository sequences,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       @Value("${app.registration.doctor-code}") String doctorCode,
                       @Value("${app.registration.staff-code}") String staffCode) {
        this.userRepository = userRepository;
        this.sequences = sequences;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.doctorCode = doctorCode;
        this.staffCode = staffCode;
    }

    @Transactional
    public UserResponse register(RegisterRequest req) {
        if (req.role() == Role.DOCTOR && !doctorCode.equals(req.registrationCode())
                || req.role() == Role.STAFF && !staffCode.equals(req.registrationCode())) {
            throw new ForbiddenException("Invalid or missing registration code");
        }
        if (req.role() == Role.DOCTOR && (req.specialization() == null || req.specialization().isBlank())) {
            throw new IllegalArgumentException("Specialization is required for a doctor");
        }
        String email = normalize(req.email());
        if (userRepository.existsByEmail(email)) {
            throw new IllegalStateException("Email already registered");
        }

        User user = new User();
        user.setName(req.name());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setPhone(req.phone());
        user.setRole(req.role());
        if (req.role() == Role.DOCTOR) {
            user.setSpecialization(req.specialization().trim());
        }
        RoleSequence sequence = sequences.findByRole(req.role())
                .orElseGet(() -> sequences.save(new RoleSequence(req.role())));
        user.setUserCode(req.role().userCode(sequence.next()));
        userRepository.save(user);
        return UserResponse.from(user);
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(normalize(req.email()))
                .filter(u -> passwordEncoder.matches(req.password(), u.getPassword()))
                .orElseThrow(() -> new SecurityException("Invalid email or password"));
        return new AuthResponse(jwtUtil.generateToken(user), user.getUserCode(),
                user.getName(), user.getRole());
    }

    public List<DoctorResponse> doctors() {
        return userRepository.findByRole(Role.DOCTOR).stream().map(DoctorResponse::from).toList();
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
