package org.example;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Controller
public class ControllerApplication {
    private final CreateUserAction createUserAction;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;


    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Authentication auth = SecurityContextHolder
                .getContext()
                .getAuthentication();

        String username = auth.getName();
        model.addAttribute("name", username);

        return "dashboard";
    }

    @GetMapping("/public/login")
    public String login(Authentication auth) {
        String username = auth.getName();

        return "Olá " + username;
    }

    @GetMapping("/public/register")
    public String withAuthPrincipal(@AuthenticationPrincipal UserDetails user) {
        String username = user.getUsername();

        return "Olá " + username;
    }

    @GetMapping("/login")
    public String register() {
        return "login";
    }

    @PostMapping("/register")
    public String registerUser( @RequestParam String username, @RequestParam String password) {
        


        UserRequestDTO us = UserRequestDTO.builder().username(username).password(password).roles(new HashSet<Role>()).build();
        if(userRepository.findByUsername(username).isPresent()){
            return "Username inválido";
        }

        createUserAction.execute(us);
        return "redirect:/login";
    }

    @GetMapping("/register")
    public String login() {
       return "register";
    }

    @GetMapping("/public/createdAdmin")
    public String createAdmin() {
        
        Set<Role> roles = new HashSet<>();

        Optional<Role> optAdmRole = roleRepository.findByName("ROLE_ADMIN");
        if(optAdmRole.isEmpty()){
            Role newAdmRole = Role.builder().name("ROLE_ADMIN").build();
            roleRepository.save(newAdmRole);
            roles.add(newAdmRole);
        }else {
            roles.add(optAdmRole.get());
        }

        UserRequestDTO us = UserRequestDTO.builder()
        .username("admin01")
        .password("1234")
        .roles(roles)       
        .build(); 

        if(userRepository.findByUsername(us.username()).isEmpty()){
            createUserAction.execute(us);
        }
        return "admin-users";
    }

     @GetMapping("/")
    public String home(Model model) {
        List<String> frases = List.of(
                "Bem-vindo ao futuro 🚀",
                "Spring + Thymeleaf = ❤️",
                "Código limpo, café forte ☕",
                "Um projeto por vez"
        );

        String fraseAleatoria = frases.get(new Random().nextInt(frases.size()));

        model.addAttribute("frase", fraseAleatoria);
        model.addAttribute("data", LocalDate.now());

        return "index";

    }
}