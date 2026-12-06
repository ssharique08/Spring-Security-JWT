package com.example.spring_security_day1.service;

import com.example.spring_security_day1.entity.Role;
import com.example.spring_security_day1.entity.Users;
import com.example.spring_security_day1.repository.RoleRepository;
import com.example.spring_security_day1.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public Users registerUser(String name, String email, String password, List<String> roleNames) {
        if (userRepository.findByEmail(email) != null) {
            throw new RuntimeException("User with email " + email + " already exists");
        }
        Users user = new Users();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));

        if (roleNames != null && !roleNames.isEmpty()) {
            List<Role> roles = roleNames.stream()
                .map(roleName -> {
                    Role role = roleRepository.findByName(roleName);
                    if (role == null) {
                        role = new Role();
                        role.setName(roleName);
                        role = roleRepository.save(role);
                    }
                    return role;
                })
                .toList();
            user.setRoles(roles);
        } else {
            Role defaultRole = roleRepository.findByName("USER");
            if (defaultRole == null) {
                defaultRole = new Role();
                defaultRole.setName("USER");
                defaultRole = roleRepository.save(defaultRole);
            }
            user.setRoles(List.of(defaultRole));
        }

        return userRepository.save(user);
    }
}
