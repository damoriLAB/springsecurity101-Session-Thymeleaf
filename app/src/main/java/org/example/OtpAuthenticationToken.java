package org.example;

import java.util.Collection;
import java.util.Collections;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;


public class OtpAuthenticationToken extends AbstractAuthenticationToken{


    private final String username;
    private final String  otp;

    public OtpAuthenticationToken(String username, String otp){
        super(Collections.emptyList());
        this.username = username;
        this.otp = otp;
        setAuthenticated(false);

    }

    public OtpAuthenticationToken(UserDetails userDetails, Collection<? extends GrantedAuthority> authorities){
        super(authorities);
        this.username = userDetails.getUsername();
        this.otp = null;
        setAuthenticated(true);
    }

    @Override
    public @Nullable Object getCredentials() {
        return otp;
    }

    @Override
    public @Nullable Object getPrincipal() {
        return username;
    }
    
}
