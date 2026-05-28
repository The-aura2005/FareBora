package com.example.may.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.may.model.FareQuote;
import com.example.may.service.FareService;

@RestController
public class FareController {

    private final FareService fareService;

    public FareController(FareService fareService) {
        this.fareService = fareService;
    }

    @GetMapping("/api/fare")
    public FareQuote fare(@RequestParam(required = false) String route,
            @RequestParam(required = false) String mode,
            @RequestParam(required = false) String time,
            @RequestParam(required = false) Integer paid) {
        return fareService.quote(route, mode, time, paid);
    }
}