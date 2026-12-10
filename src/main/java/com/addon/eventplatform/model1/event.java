package com.addon.eventplatform.model1;

import jakarta.persistence.*;

@Entity
public class event {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "org_id", nullable = false)
    private organization organization;

    @Column(unique = true, nullable = false)
    private String slug;

    private String name;
    @Column(columnDefinition = "TEXT")
    private String description;
    private String category;
    private String eventDate;
    private String startTime;
    private String endTime;
    private String mode;
    private String venue;
    private String organizerName;
    private String contactInfo;
    private String bannerUrl;
    private String logoUrl;

    private String status = "DRAFT";

    private String themeColor = "#0d6efd";
    private String fontFamily = "sans-serif";
    private String pageHeading;
    @Column(columnDefinition = "TEXT")
    private String highlights;
    @Column(columnDefinition = "TEXT")
    private String aboutSection;
    @Column(columnDefinition = "TEXT")
    private String scheduleSection;
    @Column(columnDefinition = "TEXT")
    private String speakersSection;
    @Column(columnDefinition = "TEXT")
    private String sponsorsSection;
    @Column(columnDefinition = "TEXT")
    private String faqsSection;
    private String sectionOrder = "ABOUT,SCHEDULE,SPEAKERS,SPONSORS,VENUE,FAQS,CONTACT";

    public event() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public organization getOrganization() { return organization; }
    public void setOrganization(organization organization) { this.organization = organization; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getEventDate() { return eventDate; }
    public void setEventDate(String eventDate) { this.eventDate = eventDate; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }
    public String getOrganizerName() { return organizerName; }
    public void setOrganizerName(String organizerName) { this.organizerName = organizerName; }
    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }
    public String getBannerUrl() { return bannerUrl; }
    public void setBannerUrl(String bannerUrl) { this.bannerUrl = bannerUrl; }
    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getThemeColor() { return themeColor; }
    public void setThemeColor(String themeColor) { this.themeColor = themeColor; }
    public String getFontFamily() { return fontFamily; }
    public void setFontFamily(String fontFamily) { this.fontFamily = fontFamily; }
    public String getPageHeading() { return pageHeading; }
    public void setPageHeading(String pageHeading) { this.pageHeading = pageHeading; }
    public String getHighlights() { return highlights; }
    public void setHighlights(String highlights) { this.highlights = highlights; }
    public String getAboutSection() { return aboutSection; }
    public void setAboutSection(String aboutSection) { this.aboutSection = aboutSection; }
    public String getScheduleSection() { return scheduleSection; }
    public void setScheduleSection(String scheduleSection) { this.scheduleSection = scheduleSection; }
    public String getSpeakersSection() { return speakersSection; }
    public void setSpeakersSection(String speakersSection) { this.speakersSection = speakersSection; }
    public String getSponsorsSection() { return sponsorsSection; }
    public void setSponsorsSection(String sponsorsSection) { this.sponsorsSection = sponsorsSection; }
    public String getFaqsSection() { return faqsSection; }
    public void setFaqsSection(String faqsSection) { this.faqsSection = faqsSection; }
    public String getSectionOrder() { return sectionOrder; }
    public void setSectionOrder(String sectionOrder) { this.sectionOrder = sectionOrder; }
}
