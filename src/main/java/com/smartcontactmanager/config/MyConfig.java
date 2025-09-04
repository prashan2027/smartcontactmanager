package com.smartcontactmanager.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class MyConfig {

	@Autowired
	private BCryptPasswordEncoder passwordEncoder;


    @Autowired
    public UserdetailsServiceImp userDetailsService;


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/signup/**","/forgot_password/**").permitAll()
                .requestMatchers("/home/**","/do_register/**").permitAll()
                .requestMatchers("/user/**").hasRole("user")
                .anyRequest().permitAll()
            )
//            .formLogin(Customizer.withDefaults()) // Replace with httpBasic() for APIs
            .formLogin(form -> form
            		.loginPage("/signin")
            		.loginProcessingUrl("/login")
            		.defaultSuccessUrl("/user/index",true)
            		.failureUrl("/signin?error=true")
            		.permitAll()
            		)
            .csrf(AbstractHttpConfigurer::disable)
            .build();
    }

    @Autowired
    public void configureGlobal(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder);
    }
}
