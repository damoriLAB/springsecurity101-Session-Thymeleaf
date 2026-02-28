package org.example;

import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

@Component
public class OtpAuthenticationProvider implements AuthenticationProvider {

    private final UserDetailsService userDetailsService;
    private final OtpService otpService;

    public OtpAuthenticationProvider(UserDetailsService userDetailsService, OtpService otpService){
        this.userDetailsService = userDetailsService;
        this.otpService = otpService;
    }



    @Override
    public @Nullable Authentication authenticate(Authentication authentication) throws AuthenticationException {
        System.out.println("🔥 OtpAuthenticationProvider CHAMADO");
       
        String username = authentication.getName();
        String otp = (String) authentication.getCredentials();

        if(!otpService.validateOtp(username, otp)){
            throw new BadCredentialsException("OTP INVÁLIDO");
        }

        UserDetails user = userDetailsService.loadUserByUsername(username);

        OtpAuthenticationToken token = new OtpAuthenticationToken(user, user.getAuthorities());
        System.out.println("TOKEN IS: + " + token.isAuthenticated());
        return token;
    }

    @Override
    public boolean supports(Class<?> authentication) {
         System.out.println("🧪 supports() => " + authentication.getName() + " suporte é " + OtpAuthenticationToken.class.isAssignableFrom(authentication));
        return OtpAuthenticationToken.class.isAssignableFrom(authentication);
    }
     
}      
