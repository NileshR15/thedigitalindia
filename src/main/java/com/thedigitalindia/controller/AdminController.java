package com.thedigitalindia.controller;

import com.thedigitalindia.model.ServiceItem;
import com.thedigitalindia.model.SiteSettings;
import com.thedigitalindia.repository.EnquiryRepository;
import com.thedigitalindia.repository.ServiceItemRepository;
import com.thedigitalindia.repository.SiteSettingsRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ServiceItemRepository services;
    private final EnquiryRepository enquiries;
    private final SiteSettingsRepository settingsRepo;

    public AdminController(ServiceItemRepository services,
                           EnquiryRepository enquiries,
                           SiteSettingsRepository settingsRepo) {
        this.services = services;
        this.enquiries = enquiries;
        this.settingsRepo = settingsRepo;
    }

    @GetMapping("/login")
    public String login() {
        return "admin/login";
    }

    @GetMapping({"", "/"})
    public String dashboard(Model model) {
        model.addAttribute("serviceCount", services.count());
        model.addAttribute("enquiryCount", enquiries.count());
        model.addAttribute("recentEnquiries",
                enquiries.findAllByOrderByCreatedAtDesc().stream().limit(5).toList());
        return "admin/dashboard";
    }

    // ---------- Services CRUD ----------

    @GetMapping("/services")
    public String listServices(Model model) {
        model.addAttribute("services", services.findAllByOrderBySortOrderAscIdAsc());
        return "admin/services";
    }

    @GetMapping("/services/new")
    public String newService(Model model) {
        model.addAttribute("service", new ServiceItem());
        return "admin/service-form";
    }

    @GetMapping("/services/{id}/edit")
    public String editService(@PathVariable Long id, Model model) {
        ServiceItem service = services.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Service not found: " + id));
        model.addAttribute("service", service);
        return "admin/service-form";
    }

    @PostMapping("/services/save")
    public String saveService(@Valid @ModelAttribute("service") ServiceItem service,
                              BindingResult result, RedirectAttributes flash) {
        if (result.hasErrors()) {
            return "admin/service-form";
        }
        services.save(service);
        flash.addFlashAttribute("message", "Service saved.");
        return "redirect:/admin/services";
    }

    @PostMapping("/services/{id}/delete")
    public String deleteService(@PathVariable Long id, RedirectAttributes flash) {
        services.deleteById(id);
        flash.addFlashAttribute("message", "Service deleted.");
        return "redirect:/admin/services";
    }

    // ---------- Enquiry leads ----------

    @GetMapping("/enquiries")
    public String listEnquiries(Model model) {
        model.addAttribute("enquiries", enquiries.findAllByOrderByCreatedAtDesc());
        return "admin/enquiries";
    }

    @PostMapping("/enquiries/{id}/delete")
    public String deleteEnquiry(@PathVariable Long id, RedirectAttributes flash) {
        enquiries.deleteById(id);
        flash.addFlashAttribute("message", "Enquiry deleted.");
        return "redirect:/admin/enquiries";
    }

    // ---------- Site settings ----------

    @GetMapping("/settings")
    public String settings(Model model) {
        SiteSettings settings = settingsRepo.findById(1L).orElseGet(() -> {
            SiteSettings s = new SiteSettings();
            s.setId(1L);
            return s;
        });
        model.addAttribute("settings", settings);
        return "admin/settings";
    }

    @PostMapping("/settings")
    public String saveSettings(@Valid @ModelAttribute("settings") SiteSettings settings,
                               BindingResult result, RedirectAttributes flash) {
        if (result.hasErrors()) {
            return "admin/settings";
        }
        settings.setId(1L);
        settingsRepo.save(settings);
        flash.addFlashAttribute("message", "Site settings updated. The homepage now shows the new text.");
        return "redirect:/admin/settings";
    }
}
