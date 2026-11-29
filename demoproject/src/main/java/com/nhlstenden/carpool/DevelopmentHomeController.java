package com.nhlstenden.carpool;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@Profile("dev & !prod")
public class DevelopmentHomeController
{
    @GetMapping("/")
    public String home()
    {
        // Serve the HTML file instead of writing a String into the response.
        return "forward:/home.html";
    }
}
