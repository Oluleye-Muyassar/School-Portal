package com.security.security;

import java.util.Map;

public class FacebookOAuth2UserInfo implements OAuth2UserInfo {

    private final Map<String, Object> attributes;

    public FacebookOAuth2UserInfo(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    @Override
    public String getId() {
        return (String)  attributes.get("id");
    }

    @Override
    public String getEmail() {
        return (String)  attributes.get("email");
    }

    @Override
    public String getName() {
        return (String)  attributes.get("name");
    }

    @Override
    @SuppressWarnings("unchecked")
    public String getImageUrl() {
        if(attributes.containsKey("picture")){
            Map<String, Object> pictureObj = (Map<String, Object>) attributes.get("picture");
            if(pictureObj.containsKey("data")){
                Map<String, Object> dataObj = (Map<String, Object>) pictureObj.get("data");
                if(dataObj.containsKey("url")){
                    return (String) dataObj.get("url");
                }
            }
        }
        return null;
    }
}
