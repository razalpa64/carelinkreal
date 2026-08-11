package com.carelink.model;
 
import java.time.LocalDateTime;
 
public class VitalsLog {
    private int id;
    private int patientId;
    private String bloodPressure;
    private int heartRate;
    private int bloodSugar;
    private double weight;
    private double temperature;
    private LocalDateTime loggedAt;
 
    public VitalsLog() {}
 
    public VitalsLog(int id, int patientId, String bloodPressure, int heartRate, int bloodSugar, double weight, double temperature, LocalDateTime loggedAt) {
        this.id = id;
        this.patientId = patientId;
        this.bloodPressure = bloodPressure;
        this.heartRate = heartRate;
        this.bloodSugar = bloodSugar;
        this.weight = weight;
        this.temperature = temperature;
        this.loggedAt = loggedAt;
    }
 
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
 
    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }
 
    public String getBloodPressure() { return bloodPressure; }
    public void setBloodPressure(String bloodPressure) { this.bloodPressure = bloodPressure; }
 
    public int getHeartRate() { return heartRate; }
    public void setHeartRate(int heartRate) { this.heartRate = heartRate; }
 
    public int getBloodSugar() { return bloodSugar; }
    public void setBloodSugar(int bloodSugar) { this.bloodSugar = bloodSugar; }
 
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
 
    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }
 
    public LocalDateTime getLoggedAt() { return loggedAt; }
    public void setLoggedAt(LocalDateTime loggedAt) { this.loggedAt = loggedAt; }
}
