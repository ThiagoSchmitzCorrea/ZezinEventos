package br.vianna.zezineventos.controller.publico;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PublicoController {

    @GetMapping("/")
    public String home() {
        return "publico/home";
    }

    @GetMapping("/eventos")
    public String eventos() {
        return "publico/eventos";
    }
}
