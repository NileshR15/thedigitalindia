package com.thedigitalindia.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;

/** Single-row table (id is always 1) holding editable site text. */
@Entity
@Table(name = "site_settings")
public class SiteSettings {

    @Id
    private Long id = 1L;

    @Size(max = 200)
    private String heroTitle;

    @Size(max = 500)
    private String heroSubtitle;

    @Size(max = 40)
    private String phone;

    @Size(max = 160)
    private String email;

    @Size(max = 250)
    private String address;

    public SiteSettings() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getHeroTitle() { return heroTitle; }
    public void setHeroTitle(String heroTitle) { this.heroTitle = heroTitle; }

    public String getHeroSubtitle() { return heroSubtitle; }
    public void setHeroSubtitle(String heroSubtitle) { this.heroSubtitle = heroSubtitle; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
