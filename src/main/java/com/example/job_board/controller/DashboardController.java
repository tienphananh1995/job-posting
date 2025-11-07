package com.example.job_board.controller;

import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
public class DashboardController {

    @RequestMapping(method = RequestMethod.GET, path = "/")
    public String showDashboard(Model model) {
        model.addAttribute("content", "company"); // → templates/company/list.html
        model.addAttribute("pageTitle", "Danh sách công ty");
        model.addAttribute("active", "home");
        return "dashboard"; // → templates/dashboard.html
    }
}