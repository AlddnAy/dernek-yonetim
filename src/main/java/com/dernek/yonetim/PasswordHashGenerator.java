package com.dernek.yonetim;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class PasswordHashGenerator {
    public static void main(String[] args) {
        PasswordEncoder encoder = new BCryptPasswordEncoder(10);
        String raw = args.length > 0 ? args[0] : "123456789";
        String hash = encoder.encode(raw);
        System.out.println(hash);
    }
}
