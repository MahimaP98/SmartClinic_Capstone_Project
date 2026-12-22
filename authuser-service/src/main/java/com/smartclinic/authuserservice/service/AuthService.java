package com.smartclinic.authuserservice.service;

import com.smartclinic.authuserservice.util.JwtUtil;
import com.smartclinic.authuserservice.dto.*;
import com.smartclinic.authuserservice.model.*;
import com.smartclinic.authuserservice.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleSequenceRepository sequenceRepository;
    private final PatientProfileRepository patientRepository;
    private final DoctorProfileRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;
    private final String staffCode;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, RoleSequenceRepository sequenceRepository,
                       PatientProfileRepository patientRepository, DoctorProfileRepository doctorRepository,
                       PasswordEncoder passwordEncoder, JwtUtil jwtUtil,@Value("${app.staff-code}") String staffCode) {
        this.userRepository = userRepository;
        this.sequenceRepository = sequenceRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.staffCode = staffCode;
    }

    @Transactional   // everything is saved, or nothing is
    public UserResponse register(RegisterRequest req) {
        // 1. Check the rules
        if (req.role() != Role.PATIENT && !staffCode.equals(req.staffCode())) {
            throw new IllegalArgumentException("Invalid or missing staff code");
        }
        if (req.role() == Role.DOCTOR && (req.specialization() == null || req.specialization().isBlank())) {
            throw new IllegalArgumentException("Specialization is required for a doctor");
        }
        String email = normalize(req.email());
        if (userRepository.existsByEmail(email)) {
            throw new IllegalStateException("Email already registered");
        }

        // 2. Generate the ID
        long number = sequenceRepository.lockByRole(req.role()).next();

        // 3. Save the user
        User user = new User();
        user.setUserCode(String.format("%s%04d", req.role().getPrefix(), number));
        user.setName(req.name());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setPhone(req.phone());
        user.setRole(req.role());
        userRepository.save(user);

        // 4. Create the matching profile
        if (req.role() == Role.PATIENT) {
            PatientProfile profile = new PatientProfile();
            profile.setUser(user);
            patientRepository.save(profile);
        } else if (req.role() == Role.DOCTOR) {
            DoctorProfile profile = new DoctorProfile();
            profile.setUser(user);
            profile.setSpecialization(req.specialization().trim());
            doctorRepository.save(profile);
        }
        return UserResponse.from(user);
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(normalize(req.email()))
                .orElseThrow(() -> new SecurityException("Invalid email or password"));
        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new SecurityException("Invalid email or password");
        }
        return new AuthResponse(jwtUtil.generateToken(user), user.getUserCode(),
                user.getName(), user.getRole());
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
