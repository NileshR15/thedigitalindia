package com.thedigitalindia.config;

import com.thedigitalindia.model.ServiceItem;
import com.thedigitalindia.model.SiteSettings;
import com.thedigitalindia.repository.ServiceItemRepository;
import com.thedigitalindia.repository.SiteSettingsRepository;
import org.springframework.boot.CommandLineRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds services and site settings on first run only.
 * Content is taken as-is from the existing website https://thedigitalindia.com
 * (logo, services, phone, email and address exactly as published there).
 * Everything stays editable later from the admin panel.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final ServiceItemRepository services;
    private final SiteSettingsRepository settings;

    public DataSeeder(ServiceItemRepository services, SiteSettingsRepository settings) {
        this.services = services;
        this.settings = settings;
    }

    @Override
    public void run(String... args) {
        long existing = services.count();
        log.info("DataSeeder: {} service(s) already in database", existing);
        if (existing == 0) {
            log.info("DataSeeder: services table empty — seeding the 19 default services");
            services.saveAll(List.of(
                new ServiceItem("Bulk SMS",
                    "With bulk SMS you are empowered to promote your business, increase your reach and also connect with customers instantly.",
                    "💬", 1, "sms"),
                new ServiceItem("OTP SMS",
                    "The go-to solution for security, verification, and delivery through the leading OTP SMS gateway.",
                    "🔐", 2, "sms"),
                new ServiceItem("Transactional SMS",
                    "This form of bulk SMS is suited for banks and financial services — alerts, confirmations and updates, 24x7.",
                    "🧾", 3, "sms"),
                new ServiceItem("Promotional SMS",
                    "We aim to be the leading bulk business SMS service provider that will help you increase your reach with your target audiences via offers, updates, and SMS marketing.",
                    "📣", 4, "sms"),
                new ServiceItem("Voice SMS / O.B.D",
                    "Voice SMS is the perfect alternative for response capturing through innovative SMS API.",
                    "📞", 5, "messaging"),
                new ServiceItem("RCS",
                    "Digital India Tech Pvt Ltd provides next-gen RCS messaging with rich media, verified sender ID, analytics, and seamless integration — boosting customer engagement and communication effectiveness.",
                    "💠", 6, "messaging"),
                new ServiceItem("WhatsApp Business API",
                    "Digital India Tech Pvt Ltd delivers powerful WhatsApp Business API solutions with multimedia messaging, verified profiles, real-time analytics, and CRM integration — driving trusted, efficient customer engagement at scale.",
                    "🟢", 7, "messaging"),
                new ServiceItem("Bulk Email",
                    "A great tool to be used for promotional activities or simply to keep customers or clients in the loop about products and services.",
                    "✉️", 8, "messaging"),
                new ServiceItem("Short Code",
                    "Short Codes are efficient response capturing systems that can be easily handled by an automated system.",
                    "🔢", 9, "messaging"),
                new ServiceItem("Long Code",
                    "Also known as a Virtual Mobile Number, Long Codes are the perfect tool to allow individuals to connect with brands frequently.",
                    "📱", 10, "messaging"),
                new ServiceItem("Miss Call Service",
                    "Give your customers the ease and pocket-friendly option to connect with your brand.",
                    "📲", 11, "messaging"),
                new ServiceItem("SEO",
                    "Search Engine Optimisation or SEO is a way to enhance the findability of your website on all search engines resulting in a greater inflow of customers.",
                    "🔍", 12, "sms"),
                new ServiceItem("Google Ads",
                    "Google AdWords excels at getting instant visibility across Google's search engine to reach your target audiences.",
                    "🎯", 13, "sms"),
                new ServiceItem("Social Media Marketing",
                    "Social media has massive traffic generated every day. Social media marketing takes advantage of this fact to increase reach to a larger customer base.",
                    "📸", 14, "sms"),
                new ServiceItem("Other Digital Marketing",
                    "Articulate and content-driven digital marketing solutions for better customer reach and retention.",
                    "🚀", 15, "sms"),
                new ServiceItem("CRM Solutions",
                    "Customer relationship management setup and integration with your SMS, WhatsApp and email campaigns — every lead tracked in one place.",
                    "🗂️", 16, "messaging"),
                new ServiceItem("Contact Center",
                    "Cloud contact center solutions with voice, IVR and agent tools for support and sales teams of every size.",
                    "🎧", 17, "messaging"),
                new ServiceItem("Project Development",
                    "Custom software and messaging project development — APIs, dashboards and integrations built around your business.",
                    "🛠️", 18, "messaging"),
                new ServiceItem("Website & App Development",
                    "Fast, modern websites and mobile apps for your brand, connected with SMS, OTP and WhatsApp from day one.",
                    "🌐", 19, "messaging")
            ));
            log.info("DataSeeder: seeded {} services", services.count());
        }

        // Migration for existing databases: remap old filter categories to
        // the Space categories (sms / messaging / marketing), add any missing
        // default services, so old installs match without deleting data/.
        java.util.Map<String,String> catByTitle = java.util.Map.ofEntries(
            java.util.Map.entry("Bulk SMS","sms"), java.util.Map.entry("OTP SMS","sms"),
            java.util.Map.entry("Transactional SMS","sms"), java.util.Map.entry("Promotional SMS","sms"),
            java.util.Map.entry("Voice SMS / O.B.D","messaging"), java.util.Map.entry("RCS","messaging"),
            java.util.Map.entry("WhatsApp Business API","messaging"), java.util.Map.entry("Bulk Email","messaging"),
            java.util.Map.entry("Short Code","messaging"), java.util.Map.entry("Long Code","messaging"),
            java.util.Map.entry("Miss Call Service","messaging"), java.util.Map.entry("CRM Solutions","messaging"),
            java.util.Map.entry("Contact Center","messaging"),
            java.util.Map.entry("SEO","marketing"), java.util.Map.entry("Google Ads","marketing"),
            java.util.Map.entry("Social Media Marketing","marketing"), java.util.Map.entry("Other Digital Marketing","marketing"),
            java.util.Map.entry("Project Development","marketing"), java.util.Map.entry("Website & App Development","marketing"));
        java.util.Set<String> titles = new java.util.HashSet<>();
        for (ServiceItem it : services.findAll()) {
            titles.add(it.getTitle());
            String want = catByTitle.get(it.getTitle());
            if (want != null && !want.equals(it.getCategory())) { it.setCategory(want); services.save(it); }
            else if (it.getCategory() == null || it.getCategory().isBlank() || "business".equals(it.getCategory())) {
                it.setCategory("messaging"); services.save(it);
            }
        }
        java.util.List<ServiceItem> missing = new java.util.ArrayList<>();
        if (!titles.contains("CRM Solutions")) missing.add(new ServiceItem("CRM Solutions",
            "Customer relationship management setup and integration with your SMS, WhatsApp and email campaigns — every lead tracked in one place.", "🗂️", 16, "messaging"));
        if (!titles.contains("Contact Center")) missing.add(new ServiceItem("Contact Center",
            "Cloud contact center solutions with voice, IVR and agent tools for support and sales teams of every size.", "🎧", 17, "messaging"));
        if (!titles.contains("Project Development")) missing.add(new ServiceItem("Project Development",
            "Custom software and messaging project development — APIs, dashboards and integrations built around your business.", "🛠️", 18, "marketing"));
        if (!titles.contains("Website & App Development")) missing.add(new ServiceItem("Website & App Development",
            "Fast, modern websites and mobile apps for your brand, connected with SMS, OTP and WhatsApp from day one.", "🌐", 19, "marketing"));
        if (!missing.isEmpty()) {
            services.saveAll(missing);
            log.info("DataSeeder: added {} missing default service(s); total now {}", missing.size(), services.count());
        }

        if (!settings.existsById(1L)) {
            SiteSettings s = new SiteSettings();
            s.setId(1L);
            s.setHeroTitle("#1 Bulk SMS Service — Send SMS Online at Low Cost");
            s.setHeroSubtitle("We at The Digital India provide market-leading digital services to provide "
                    + "brand recognition and reach. Our solution-driven attitude helps take your business to new heights.");
            s.setPhone("+91 7066660010");
            s.setEmail("info@thedigitalindia.com");
            s.setAddress("202, Hilton Arcade Shopping Center, Above Punjab National Bank, "
                    + "Evershine City, Vasai (E), Mumbai 401208");
            settings.save(s);
        }
    }
}
