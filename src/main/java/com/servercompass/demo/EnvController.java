package com.servercompass.demo;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class EnvController {

    private static final List<String> PUBLIC_KEYS = List.of(
            "APP_NAME", "API_URL", "ENVIRONMENT", "VERSION"
    );

    private List<Map<String, String>> getPublicEnvs() {
        List<Map<String, String>> envs = new ArrayList<>();
        for (String key : PUBLIC_KEYS) {
            String value = System.getenv(key);
            Map<String, String> entry = new LinkedHashMap<>();
            entry.put("key", key);
            entry.put("value", value != null ? value : "Not set");
            envs.add(entry);
        }
        return envs;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("envs", getPublicEnvs());
        model.addAttribute("title", getEnvOrDefault("APP_NAME", "ServerCompass Spring Boot Demo"));
        return "home";
    }

    @GetMapping("/api/env")
    @ResponseBody
    public Map<String, Object> apiEnv() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("envs", getPublicEnvs());
        return response;
    }

    @GetMapping("/health")
    @ResponseBody
    public Map<String, String> health() {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("status", "ok");
        response.put("service", "servercompass-spring-boot-demo");
        return response;
    }

    private String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return value != null ? value : defaultValue;
    }
}
