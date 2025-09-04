package com.example.Security;

import com.example.Constant.Constant;
import com.example.exception.CustomMessageExeception;
import com.example.model.User;
import com.example.repository.userRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class CustomUserDetailService implements UserDetailsService {

    private final userRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return this.customUserDetail(username);
    }

    public CustomUserDetail customUserDetail(String username) {
        Optional<User> user = userRepository.findAllByUsernameAndStatus(username, Constant.ACT);
        if(user.isEmpty()){
            log.warn("username {} unauthorized",username);
            throw new CustomMessageExeception("unauthorized", String.valueOf(HttpStatus.UNAUTHORIZED.value()));
        }
        return new CustomUserDetail(
                user.get().getUsername(),
                user.get().getPassword(),
                user.get().getRoles().stream().map(
                        role -> new SimpleGrantedAuthority(role.getName()))
                        .collect(Collectors.toList())

        );
    }

}
