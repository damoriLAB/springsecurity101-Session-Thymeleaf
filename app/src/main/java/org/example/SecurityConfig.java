package org.example;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http, OtpAuthenticationProvider otpProvider,
                        OtpAuthenticationFilter otpFilter)
                        throws Exception {

                http

                                .addFilterBefore(otpFilter, UsernamePasswordAuthenticationFilter.class)
                                .authenticationProvider(otpProvider)
                                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
                                .csrf(csrf -> csrf.disable())
                                // Por padrão, o Spring bloqueia isso para evitar "Clickjacking"
                                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/public/**").permitAll()
                                                .requestMatchers("/", "/login", "/register", "/otp/**").permitAll()
                                                .requestMatchers("/resources/**", "/.well-know/**").permitAll()
                                                .requestMatchers(HttpMethod.GET, "/h2-console/**").permitAll()
                                                .requestMatchers(HttpMethod.POST, "/h2-console/**").permitAll()
                                                .requestMatchers("/dashboard").authenticated()
                                                .requestMatchers("/admin/**").hasRole("ADMIN")
                                                .anyRequest().authenticated())
                                .formLogin(form -> form
                                                .loginPage("/login")
                                                .defaultSuccessUrl("/dashboard", true)
                                                .failureUrl("/login?error=true")
                                                .permitAll())
                                .logout(logout -> logout
                                                .logoutUrl("/logout")
                                                .logoutSuccessUrl("/"))
                                .sessionManagement(session -> session
                                                .maximumSessions(1));

                return http.build();
        }

        /*
         * @Bean
         * public UserDetailsService userDetailsService() {
         * UserDetails user = User.withUsername("user")
         * .password(passwordEncoder().encode("123"))
         * .roles("USER")
         * .build();
         * 
         * UserDetails admin = User.withUsername("admin")
         * .password(passwordEncoder().encode("123"))
         * .roles("ADMIN")
         * .build();
         * 
         * return new InMemoryUserDetailsManager(user, admin);
         * }
         */

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        public AuthenticationManager authenticationManagerer(
                        AuthenticationConfiguration configuration) throws Exception {
                return configuration.getAuthenticationManager();
        }

        @Bean
        public AuthenticationManager authenticationManager(
                        HttpSecurity http,
                        OtpAuthenticationProvider otpProvider, DaoAuthenticationProvider daoProvider) throws Exception {

                return http.getSharedObject(AuthenticationManagerBuilder.class)
                                .authenticationProvider(daoProvider)
                                .authenticationProvider(otpProvider)
                                
                                .build();
        }

        @Bean
        public OtpAuthenticationFilter otpAuthenticationFilter(AuthenticationManager authenticationManager) {
                var filter = new OtpAuthenticationFilter();
                filter.setAuthenticationManager(authenticationManager);
                return filter;

        }

        @Bean
        public DaoAuthenticationProvider daoAuthenticationProvider(
                        UserDetailsService userDetailsService,
                        PasswordEncoder passwordEncoder) {

                DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
                provider.setPasswordEncoder(passwordEncoder);

                return provider;
        }

}
