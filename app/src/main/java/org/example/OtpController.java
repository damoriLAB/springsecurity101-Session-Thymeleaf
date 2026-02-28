package org.example;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Controller
@RequestMapping("/otp")
public class OtpController {
    private final OtpService otpService;

    @GetMapping("/login")
    public String loginPage() {
        return "login-otp";
    }

    @PostMapping("/generate")
    public String generateOtp(
            @RequestParam String username,
            Model model) {

        otpService.generateOtp(username);

        model.addAttribute("success",
                "Código OTP gerado e enviado!");
        model.addAttribute("username", username);

        return "login-otp";
    }
    
}
