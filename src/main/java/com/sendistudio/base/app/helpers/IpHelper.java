package com.sendistudio.base.app.helpers;

import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class IpHelper {

    /**
     * The client address. With {@code server.forward-headers-strategy=native} Tomcat has already resolved it from
     * {@code X-Forwarded-For}, reading from the right past trusted internal proxies only, so a client cannot spoof
     * it by sending the header itself. Never parse forwarding headers by hand.
     */
    public String getClientIp(HttpServletRequest request) {
        return request.getRemoteAddr();
    }
}
