package com.pinmarket.controller;

import com.pinmarket.dto.ApiDtos.BoutiqueDto;
import com.pinmarket.dto.ApiDtos.BoutiqueSummaryDto;
import com.pinmarket.service.BoutiqueService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/boutiques")
public class BoutiqueController {
    private final BoutiqueService boutiques;

    public BoutiqueController(BoutiqueService boutiques) {
        this.boutiques = boutiques;
    }

    @GetMapping
    public java.util.List<BoutiqueSummaryDto> list() {
        return boutiques.list();
    }

    @GetMapping("/{sellerId}")
    public BoutiqueDto get(
        @PathVariable String sellerId,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int limit
    ) {
        return boutiques.get(sellerId, page, limit);
    }
}
