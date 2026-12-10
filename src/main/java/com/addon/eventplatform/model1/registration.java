package com.addon.eventplatform.model1;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class registration {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String registrationCode;

    @ManyToOne
    @JoinColumn(name = "event_id", nullable = false)
    private event event;

    @ManyToOne
    @JoinColumn(name = "ticket_id", nullable = false)
    private ticketcategory ticketCategory;

    private String participantName;
    private String participantEmail;
    private String participantPhone;

    @Column(columnDefinition = "TEXT")
    private String formResponsesJson;

    private LocalDateTime registeredAt = LocalDateTime.now();

    public registration() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRegistrationCode() { return registrationCode; }
    public void setRegistrationCode(String registrationCode) { this.registrationCode = registrationCode; }
    public event getEvent() { return event; }
    public void setEvent(event event) { this.event = event; }
    public ticketcategory getTicketCategory() { return ticketCategory; }
    public void setTicketCategory(ticketcategory ticketCategory) { this.ticketCategory = ticketCategory; }
    public String getParticipantName() { return participantName; }
    public void setParticipantName(String participantName) { this.participantName = participantName; }
    public String getParticipantEmail() { return participantEmail; }
    public void setParticipantEmail(String participantEmail) { this.participantEmail = participantEmail; }
    public String getParticipantPhone() { return participantPhone; }
    public void setParticipantPhone(String participantPhone) { this.participantPhone = participantPhone; }
    public String getFormResponsesJson() { return formResponsesJson; }
    public void setFormResponsesJson(String formResponsesJson) { this.formResponsesJson = formResponsesJson; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
}


