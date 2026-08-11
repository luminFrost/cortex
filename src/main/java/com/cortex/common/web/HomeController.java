package com.cortex.common.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

/**
 * 홈 및 헬스체크.
 *
 * <p>Phase 1에서 루트는 개념 목록으로 보낸다.
 * Phase 4에서 "오늘의 학습" 화면(SCR-01)이 생기면 그것이 홈이 된다.
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/concepts";
    }

    @GetMapping("/api/health")
    @ResponseBody
    public Map<String, String> health() {
        return Map.of("status", "UP", "app", "cortex");
    }
}
