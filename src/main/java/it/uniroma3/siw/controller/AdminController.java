package it.uniroma3.siw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import it.uniroma3.siw.service.AutoreService;
import it.uniroma3.siw.service.CorsoService;
import it.uniroma3.siw.service.UserService;

@Controller
public class AdminController {

    @Autowired
    private CorsoService corsoService;

    @Autowired
    private AutoreService autoreService;

    @Autowired
    private UserService userService;

    @GetMapping("/admin")
    public String adminHome(Model model) {
        model.addAttribute("numCorsi", corsoService.count());
        model.addAttribute("numAutori", autoreService.count());
        model.addAttribute("numUtenti", userService.count());
        return "admin/home";
    }
}