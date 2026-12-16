package com.rajvastra.ecommerce.common.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccessController {
    @GetMapping("/403")
    public String forbidden() {
        return "error/403";
    }
}

