package org.example;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CreateUserAction {
    
    private final PasswordEncoder encoder;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    

    public UserEntity execute (UserRequestDTO requestBody) {

        Set<Role> roles = new HashSet<>();
        
        if(requestBody.roles().isEmpty()){
            Optional<Role> user_role = roleRepository.findByName("ROLE_USER");

            if(user_role.isEmpty()) {
                Role createUserRole = Role.builder().name("ROLE_USER").build();
                roleRepository.save(createUserRole);
                roles.add(createUserRole);
            } else {
                roles.add(user_role.get());
            }
        }else {
            roles.addAll(requestBody.roles());
        }

        UserEntity user = UserEntity.builder()
        .username(requestBody.username())
        .password(encoder.encode(requestBody.password()))
        .roles(roles)
        .build();

        userRepository.save(user);

        return user;
    }

}
