package com.security.security;

import com.security.Model.AuthProvider;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;

import java.util.Map;

public class OAuth2UserInfoFactory {

    public static OAuth2UserInfo getOAuth2UserInfo(AuthProvider provider, Map<String, Object> attributes) {
        return switch (provider){
            case GOOGLE -> new GoogleOAuth2UserInfo(attributes);
            case GITHUB ->  new GithubOAuth2UserInfo(attributes);
            case FACEBOOK -> new FacebookOAuth2UserInfo(attributes);
            default -> throw new OAuth2AuthenticationException("Sorry! Login with " + provider + " is not supported yet.");
        };
    }
}
