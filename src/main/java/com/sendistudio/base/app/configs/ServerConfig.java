package com.sendistudio.base.app.configs;

import java.net.InetAddress;
import java.net.UnknownHostException;

import org.springframework.boot.web.server.ConfigurableWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sendistudio.base.app.helpers.ProfileHelper;
import com.sendistudio.base.app.properties.ServerProperties;

/*
 * Port and bind address come from the active profile's block in properties/server.yaml.
 */
@Configuration
public class ServerConfig {

    @Bean
    WebServerFactoryCustomizer<ConfigurableWebServerFactory> profileServerCustomizer(ProfileHelper profile,
            ServerProperties server) {
        return factory -> {
            ServerProperties.Env config = profile.pick(server.getLocal(), server.getStaging(), server.getProd());
            factory.setPort(Integer.parseInt(config.getPort()));
            try {
                factory.setAddress(InetAddress.getByName(config.getAddress()));
            } catch (UnknownHostException e) {
                throw new IllegalStateException("Invalid server address for profile " + profile.active() + ": "
                        + config.getAddress(), e);
            }
        };
    }
}
