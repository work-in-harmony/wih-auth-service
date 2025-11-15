package com.elu.wihauthservice.service;

import com.elu.wihauthservice.config.OAuth2AuthenticationSuccessHandler;
import com.elu.wihauthservice.model.Users;
import com.elu.wihauthservice.repo.UsersRepo;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private UsersRepo usersRepo;

    Logger LOGGER = LoggerFactory.getLogger(OAuth2AuthenticationSuccessHandler.class);

    public AppUserDetailsService(UsersRepo usersRepo) {
        this.usersRepo = usersRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        LOGGER.info("loadUserByUsername");
        LOGGER.info("INNCOMING EMAIL " + email);
        Users exsistingUser = usersRepo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(email));

        LOGGER.info(exsistingUser.toString());

        GrantedAuthority grantedAuthority =
            new SimpleGrantedAuthority(exsistingUser.getRoleAuthorization().name());

        return new User(
                exsistingUser.getEmail(),
                exsistingUser.getPasswordHash(),
                List.of(grantedAuthority)
        );
    }
}
