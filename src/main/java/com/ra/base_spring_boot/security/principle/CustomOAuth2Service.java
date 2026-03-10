package com.ra.base_spring_boot.security.principle;

import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.OAuth2AuthenticationProcessingException;
import com.ra.base_spring_boot.model.Role;
import com.ra.base_spring_boot.model.User;
import com.ra.base_spring_boot.model.constants.Provider;
import com.ra.base_spring_boot.model.constants.RoleName;
import com.ra.base_spring_boot.model.constants.Status;
import com.ra.base_spring_boot.repository.IUserRepository;
import com.ra.base_spring_boot.services.IRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CustomOAuth2Service extends OidcUserService {

    private final IUserRepository userRepository;
    private final IRoleService roleService;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser user= super.loadUser(userRequest);
        Set<Role> roleSet = new HashSet<>();
        roleSet.add(roleService.findByRoleName(RoleName.ROLE_USER));


        Optional<User> existingUser = Optional.ofNullable( userRepository.findByEmail(user.getEmail()));


        if (existingUser.isPresent()) {
            User dbUser = existingUser.get();
            if(existingUser.get().getStatus().equals(Status.BLOCKED)) {
                throw new  OAuth2AuthenticationProcessingException("This account is banned from app");
            }

            if (!dbUser.getProvider().equals(Provider.GOOGLE)) {

                throw new OAuth2AuthenticationProcessingException("This email is already registered with LOCAL login.");

            }
            return new CustomOAuth2User(user,dbUser.getRoles().stream().map(role -> new SimpleGrantedAuthority(role.getRoleName().toString())).toList());

        } else {

            User newUser = User.builder()
                    .firstName(user.getGivenName())
                    .email(user.getEmail())
                    .status(Status.ACTIVE)
                    .provider(Provider.GOOGLE)
                    .createdAt(LocalDateTime.now())
                    .avatar(user.getPicture())
                    .points(0)
                    .dateVerify(LocalDateTime.now())
                    .roles(new ArrayList<>(roleSet))
                    .build();
            userRepository.save(newUser);

            return new CustomOAuth2User(user,newUser.getRoles().stream().map(role -> new SimpleGrantedAuthority(role.getRoleName().toString())).toList());

        }
    }
}