package org.example;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class OtpService {
    private final Map<String, String> otpStorage = new ConcurrentHashMap<>();
    
    public void generateOtp(String username) {
        String code = String.valueOf(new Random().nextInt(900000) + 1000000);
        otpStorage.put(username, code);

        System.out.println("OTP - USER: "+ username + " / CODE: "+code);
    }

    public boolean validateOtp(String username, String otp){
        String stored = otpStorage.get(username);
        return stored != null && stored.equals(otp);
    }
}
