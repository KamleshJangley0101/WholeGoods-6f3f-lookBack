package com.jlg.gateway.wholegoods.security;

import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import com.jlg.gateway.wholegoods.configuration.WholeGoodsUserConfig;


@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
@Configuration
public class SecurityConfiguration
{
	private static final Logger LOG = LoggerFactory.getLogger(SecurityConfiguration.class);

	@Autowired
	protected WholeGoodsUserConfig userConfig;

	@Bean
    public AuthenticationManager authenticationManager(HttpSecurity httpSecurity, UserDetailsService userDetailsService, BCryptPasswordEncoder bCryptPasswordEncoder) throws Exception {
        AuthenticationManagerBuilder authenticationManagerBuilder = httpSecurity.getSharedObject(AuthenticationManagerBuilder.class);
        authenticationManagerBuilder.userDetailsService(userDetailsService)
          .passwordEncoder(bCryptPasswordEncoder);
        return authenticationManagerBuilder.build();
    }
	
	
	@Bean
    public UserDetailsService userDetailsService(BCryptPasswordEncoder bCryptPasswordEncoder) {
    	InMemoryUserDetailsManager manager = new InMemoryUserDetailsManager();
    	Set<String>	usernames	= userConfig.getUsernames();
    	for (String username : usernames) {
    		WholeGoodsUserConfig.User	user = userConfig.get(username);
    		if (user.isValid()) {
				manager.createUser(User.withUsername(user.getUsername()).password(bCryptPasswordEncoder.encode(user.getPassword())).roles(user.getRoles()).build());
				LOG.info("Add authentication for {} {}", user.getUsername(), user.getRoles() );
			}
    	}		
		
        return manager;
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
    		LOG.info("Adding DAM endpoints on the permit all");
	        return httpSecurity
	            .csrf(csrf -> csrf.disable())
	            .authorizeHttpRequests(auth -> auth
	                .requestMatchers(new AntPathRequestMatcher("/swagger-ui/**")).permitAll()
	                .requestMatchers(new AntPathRequestMatcher("/v3/api-docs/**")).permitAll()
	                .requestMatchers(new AntPathRequestMatcher("/swagger-ui.html")).permitAll() 
	                .requestMatchers(new AntPathRequestMatcher("/status")).permitAll()
	                .requestMatchers(new AntPathRequestMatcher("/api/v1/arSearch")).permitAll()
	                .requestMatchers(new AntPathRequestMatcher("/api/v2/arSearch")).permitAll()
	                .requestMatchers(new AntPathRequestMatcher("/api/v2/token")).permitAll()
	                .requestMatchers(new AntPathRequestMatcher("/api/v1/machineImages")).permitAll()
	                .requestMatchers(new AntPathRequestMatcher("/api/v2/machineImages")).permitAll()
	                .requestMatchers(new AntPathRequestMatcher("/api/v1/machineImage/**")).permitAll()
	                .requestMatchers(new AntPathRequestMatcher("/api/v1/partImage**")).permitAll()
	                .requestMatchers(new AntPathRequestMatcher("/api/v2/partImage**")).permitAll()
	                .requestMatchers(new AntPathRequestMatcher("/actuator/prometheus")).permitAll()
	                .anyRequest().authenticated()
	            )
	            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
	            .httpBasic(Customizer.withDefaults())
	            .build();
	    }
	 
	    @Bean
	    public BCryptPasswordEncoder bCryptPasswordEncoder() {
	        return new BCryptPasswordEncoder();
	    }
    
}