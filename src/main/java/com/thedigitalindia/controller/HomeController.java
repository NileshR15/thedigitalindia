package com.thedigitalindia.controller;

import com.thedigitalindia.model.Enquiry;
import com.thedigitalindia.repository.EnquiryRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Homepage "/" is the exact exported website, served unchanged as a static
 * resource from src/main/resources/static/index.html (Spring Boot welcome
 * page). This controller only handles enquiry submissions for the admin panel.
 */
@Controller
public class HomeController {

    private final EnquiryRepository enquiries;

    public HomeController(EnquiryRepository enquiries) {
        this.enquiries = enquiries;
    }

    @PostMapping("/enquiry")
    public String submitEnquiry(@Valid @ModelAttribute("enquiry") Enquiry enquiry,
                                BindingResult result, HttpSession session) {
        if (result.hasErrors()) {
            return "redirect:/#quote";
        }
        enquiry.setId(null);
        enquiries.save(enquiry);
        return "redirect:/?sent=true#contact";
    }
}
