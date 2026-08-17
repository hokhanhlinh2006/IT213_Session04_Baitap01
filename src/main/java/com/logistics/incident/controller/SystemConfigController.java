package com.logistics.incident.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/incident")
public class SystemConfigController {

    private final Environment environment;

    @Value("${llm.config.provider:Unknown}")
    private String llmProvider;

    @Value("${llm.config.model-name:Unknown}")
    private String llmModelName;

    public SystemConfigController(Environment environment) {
        this.environment = environment;
    }

    @GetMapping("/config")
    public Map<String, Object> getSystemConfig() {
        Map<String, Object> configInfo = new HashMap<>();
        
        // Lấy danh sách các profile đang active
        String[] activeProfiles = environment.getActiveProfiles();
        configInfo.put("active_profiles", activeProfiles.length > 0 ? activeProfiles : new String[]{"default"});
        
        // Thông tin cấu hình LLM đang hoạt động
        configInfo.put("llm_provider", llmProvider);
        configInfo.put("llm_model", llmModelName);
        configInfo.put("status", "System is Ready");
        
        return configInfo;
    }
}
