package com.sendistudio.base.app.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sendistudio.base.app.properties.SecurityProperties;
import com.sendistudio.base.app.utils.JwtTokenUtil;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class JwtTokenConfig {

    private final SecurityProperties securityProperties;

    @Bean
    JwtTokenUtil.AccessToken accessToken() {
        return new JwtTokenUtil.AccessToken(securityProperties.getJwt().getAccessSecret());
    }

    @Bean
    JwtTokenUtil.RefreshToken refreshToken() {
        return new JwtTokenUtil.RefreshToken(securityProperties.getJwt().getRefreshSecret());
    }

    @Bean
    JwtTokenUtil.ForgotPasswordToken forgotPasswordToken() {
        return new JwtTokenUtil.ForgotPasswordToken(securityProperties.getJwt().getForgotPasswordSecret());
    }
}
