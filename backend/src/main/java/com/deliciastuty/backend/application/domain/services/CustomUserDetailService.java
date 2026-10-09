package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.out.mysql.UserEntity;
import com.deliciastuty.backend.application.adapters.out.contracts.UserOutputPort;
import com.deliciastuty.backend.application.domain.objects.User;
import com.deliciastuty.backend.application.infra.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailService implements UserDetailsService {

    private final UserOutputPort userOutputPort;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity entity = userOutputPort.findByEmailUserDetails(username)
                .orElseThrow(() -> new UsernameNotFoundException("User with this email has no found."));

        // converte para o obj de users (fora de entity)
        User user = new User(
                entity.getId(),
                entity.getName(),
                entity.getCpf(),
                entity.getEmail(),
                entity.getPhone(),
                entity.getRole(),
                entity.getMultifactorEnabled(),
                entity.getMultifactorSecret(),
                entity.getPassword()
        );

        return new UserDetailsImpl(user);
    }
}
