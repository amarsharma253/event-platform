package com.addon.eventplatform.model1;

import jakarta.persistence.*;

@Entity
public class formfield {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "event_id", nullable = false)
    private event event;

    private String label;
    private String fieldType;
    private boolean required;
    private String optionsCsv;
    private int sortOrder;

    public formfield() {}

    public formfield(Long id, event event, String label, String fieldType, boolean required, String optionsCsv, int sortOrder) {
        this.id = id;
        this.event = event;
        this.label = label;
        this.fieldType = fieldType;
        this.required = required;
        this.optionsCsv = optionsCsv;
        this.sortOrder = sortOrder;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public event getEvent() { return event; }
    public void setEvent(event event) { this.event = event; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getFieldType() { return fieldType; }
    public void setFieldType(String fieldType) { this.fieldType = fieldType; }
    public boolean isRequired() { return required; }
    public void setRequired(boolean required) { this.required = required; }
    public String getOptionsCsv() { return optionsCsv; }
    public void setOptionsCsv(String optionsCsv) { this.optionsCsv = optionsCsv; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}



