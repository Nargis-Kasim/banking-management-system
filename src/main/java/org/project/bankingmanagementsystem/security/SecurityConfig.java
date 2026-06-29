    package org.project.bankingmanagementsystem.security;

    import org.project.bankingmanagementsystem.repository.UserRepository;
    import org.springframework.context.annotation.Bean;
    import org.springframework.context.annotation.Configuration;
    import org.springframework.security.authentication.AuthenticationManager;
    import org.springframework.security.authentication.AuthenticationProvider;
    import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
    import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
    import org.springframework.security.config.annotation.web.builders.HttpSecurity;
    import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
    import org.springframework.security.config.http.SessionCreationPolicy;
    import org.springframework.security.core.userdetails.UserDetailsService;
    import org.springframework.security.core.userdetails.UsernameNotFoundException;
    import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
    import org.springframework.security.crypto.password.PasswordEncoder;
    import org.springframework.security.web.SecurityFilterChain;
    import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

    import java.util.ArrayList;



    @Configuration
    @EnableWebSecurity
    public class SecurityConfig {

        private final JwtAuthenticationFilter jwtAuthenticationFilter;
        private final UserRepository userRepository;

        //Inject both custom interceptor filter AND our user database repository

        public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter, UserRepository userRepository) {
            this.jwtAuthenticationFilter = jwtAuthenticationFilter;
            this.userRepository = userRepository;
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationProvider authenticationProvider) throws Exception{
            http
                    // 1. Disable CSRF because JWT token protect us from cross-site attacks
                    .csrf(csrf -> csrf.disable())
                    // 2. Configure which URLs are public vs private
                    .authorizeHttpRequests(auth -> auth
                            .requestMatchers("/api/auth/**", "/error").permitAll() // Login & Register endpoints are completely open!
                            .requestMatchers("/api/account/**").authenticated()
                            .requestMatchers("/api/transactions/**").authenticated()
                            .anyRequest().authenticated()                 // Every other endpoint requires a valid JWT token
                    )
                    // 3. Make the app Stateless (Do not save sessions in memory; verify the JWT on every single request)
                    .sessionManagement(session -> session
                            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                    )
                    // 4. Add our custom JWT filter right before the standard username/password filter runs
                    .authenticationProvider(authenticationProvider)
                    .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
                return http.build();
        }

        // Tell spring how to search for users in MYSQL database using "userName"
        @Bean
        public UserDetailsService userDetailsService(){
            return userName  -> userRepository.findByUserName(userName)
                    .map(user -> new org.springframework.security.core.userdetails.User(
                            user.getUserName(),
                            user.getPassword(),
                            new ArrayList<>()
                    ))
                    .orElseThrow(() -> new UsernameNotFoundException("User not found: " + userName));
        }
        // 2. Your Custom DB Provider linking user details and your password encoder
        @Bean
        public org.springframework.security.authentication.AuthenticationProvider authenticationProvider(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder)
        {
            org.springframework.security.authentication.dao.DaoAuthenticationProvider authProvider =
                    new org.springframework.security.authentication.dao.DaoAuthenticationProvider(userDetailsService);

            authProvider.setPasswordEncoder(passwordEncoder);
            return authProvider;
        }


        // Helper Bean 1: Encrypts plain - text passwords before storing them in MySQL
        @Bean
        public PasswordEncoder passwordEncoder(){
            return new BCryptPasswordEncoder();
        }

        //Helper Bean 2: The authentication broken that handles looking up user and validating credentials
        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception{
            return config.getAuthenticationManager();
        }
    }
