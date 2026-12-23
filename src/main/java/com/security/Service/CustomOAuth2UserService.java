package com.security.Service;

import com.security.Model.AuthProvider;
import com.security.Model.Role;
import com.security.Model.User;
import com.security.Repo.UserRepo;
import com.security.security.OAuth2UserInfo;
import com.security.security.OAuth2UserInfoFactory;
import com.security.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepo userRepo;

    public OAuth2User loadUser (OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {

        OAuth2User oAuth2User =  super.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId().toUpperCase();

        AuthProvider provider  = AuthProvider.valueOf(registrationId);

        Map<String, Object> attributes = oAuth2User.getAttributes();

        OAuth2UserInfo oAuth2UserInfo = OAuth2UserInfoFactory.getOAuth2UserInfo(provider, attributes);

        if (oAuth2UserInfo.getEmail() == null ||oAuth2UserInfo.getEmail().isEmpty()) {

            throw new OAuth2AuthenticationException("email not found from provider");
        }

        User user = userRepo.findByEmail(oAuth2UserInfo.getEmail()).orElse(null);
        if (user != null) {
            user  = updateExistingUser(user,provider,oAuth2UserInfo);
        } else{
            user = createUser(provider,oAuth2UserInfo);
        }

        return new UserPrincipal(user);
    }

    private User createUser(AuthProvider provider, OAuth2UserInfo oAuth2UserInfo) {
        String[] name= oAuth2UserInfo.getName().split(" ",2);
        String firstName = name.length > 0 ? name[0] : "User ";
        String lastName = name.length > 1 ? name[1] : "";

        User user = User.builder().
                firstName(firstName)
                .lastName(lastName)
                .email(oAuth2UserInfo.getEmail())
                .password(null)
                .role(Role.STUDENT)
                .provider(provider)
                .providerId(oAuth2UserInfo.getId())
                .imageUrl(oAuth2UserInfo.getImageUrl())
                .enabled(true)
                .emailVerified(true)
                .build();
        return userRepo.save(user);
    }

    private User updateExistingUser(User existingUser, AuthProvider provider, OAuth2UserInfo oAuth2UserInfo) {

        if(existingUser.getProvider() != provider) {
            existingUser.linkProvider(provider,oAuth2UserInfo.getId(),oAuth2UserInfo.getImageUrl());
        }

        if(oAuth2UserInfo.getImageUrl() != null && !oAuth2UserInfo.getImageUrl().isEmpty()) {
            existingUser.setImageUrl(oAuth2UserInfo.getImageUrl());
        }

        if(oAuth2UserInfo.getName() != null && !oAuth2UserInfo.getName().isEmpty()) {
            String[] nameParts = oAuth2UserInfo.getName().split(" ", 2);
            if(nameParts.length > 0) {
                existingUser.setFirstName(nameParts[0]);
            }
            if(nameParts.length > 1) {
                existingUser.setLastName(nameParts[1]);
            }
        }
        existingUser.updateLastLogin();
        return userRepo.save(existingUser);
    }
}
