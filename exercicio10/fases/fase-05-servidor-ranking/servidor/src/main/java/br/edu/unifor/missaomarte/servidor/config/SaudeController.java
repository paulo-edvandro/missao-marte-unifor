package br.edu.unifor.missaomarte.servidor.config;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
public class SaudeController {
    @GetMapping("/api/saude")
    public Map<String, String> saude() { return Map.of("status", "ok"); }
}
