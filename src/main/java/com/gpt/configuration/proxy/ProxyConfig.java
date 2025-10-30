package com.gpt.configuration.proxy;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.InetSocketAddress;
import java.net.Proxy;

@Configuration
public class ProxyConfig {

    @Value("${proxy.enabled:true}")
    private boolean proxyEnabled;

    @Value("${proxy.host:127.0.0.1}")
    private String proxyHost;

    @Value("${proxy.port:1080}")
    private int proxyPort;

    @Value("${proxy.type:SOCKS}")
    private String proxyType;

    /**
     * ساخت Bean از نوع Proxy که قابل تزریق در سایر کلاس‌هاست
     */
    @Bean
    public Proxy proxy() {
        if (!proxyEnabled) {
            return Proxy.NO_PROXY;
        }

        Proxy.Type type = proxyType.equalsIgnoreCase("HTTP")
                ? Proxy.Type.HTTP
                : Proxy.Type.SOCKS;

        return new Proxy(type, new InetSocketAddress(proxyHost, proxyPort));
    }
}
