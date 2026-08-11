package com.carelink.model;

import java.time.LocalDateTime;

public class EmergencyContact {
    private int id;
    private int patientId;
    private String name;
    private String relationship;
    private String phone;
    private String email;
    private int priority;
    private boolean primaryContact;
    private LocalDateTime createdAt;

    public EmergencyContact() {}

    public EmergencyContact(int id, int patientId, String name, String relationship, String phone, 
                            String email, int priority, boolean primaryContact) {
        this.id = id;
        this.patientId = patientId;
        this.name = name;
        this.relationship = relationship;
        this.phone = phone;
        this.email = email;
        this.priority = priority;
        this.primaryContact = primaryContact;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public boolean isPrimaryContact() { return primaryContact; }
    public void setPrimaryContact(boolean primaryContact) { this.primaryContact = primaryContact; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
