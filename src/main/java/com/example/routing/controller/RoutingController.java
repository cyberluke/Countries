package com.example.routing.controller;

import com.example.routing.model.RouteResponse;
import com.example.routing.service.RouteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RoutingController {

    private final RouteService routeService;

    public RoutingController(RouteService routeService) {
        this.routeService = routeService;
    }

    @GetMapping("/routing/{origin}/{destination}")
    public RouteResponse route(@PathVariable String origin, @PathVariable String destination) {
        return new RouteResponse(routeService.findRoute(origin, destination));
    }
}
