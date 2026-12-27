package com.thedigitalindia.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "services")
public class ServiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    @Size(max = 120)
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 1000)
    private String description;

    /** A short symbol/emoji shown on the service card, e.g. 💬 */
    @Size(max = 16)
    private String icon;

    /** Filter category: sms, marketing or business (matches Space website). */
    @Size(max = 32)
    private String category = "sms";

    private int sortOrder;

    public ServiceItem() {
    }

    public ServiceItem(String title, String description, String icon, int sortOrder) {
        this(title, description, icon, sortOrder, "sms");
    }

    public ServiceItem(String title, String description, String icon, int sortOrder, String category) {
        this.title = title;
        this.description = description;
        this.icon = icon;
        this.sortOrder = sortOrder;
        this.category = category;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
