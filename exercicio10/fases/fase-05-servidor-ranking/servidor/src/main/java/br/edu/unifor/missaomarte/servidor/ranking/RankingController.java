package br.edu.unifor.missaomarte.servidor.ranking;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class RankingController {
    private final RankingService service;
    public RankingController(RankingService service) { this.service = service; }
    @GetMapping("/api/ranking")
    public List<RankingItem> ranking() { return service.top10(); }
}
