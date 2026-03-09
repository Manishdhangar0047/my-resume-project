package com.example.airesumepro;

import jakarta.persistence.*;

@Entity
public class CandidateRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String phone;
    private int score;
    private String status = "Pending";

    @Column(length = 5000)
    private String aiFeedback;

    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] fileData;

    public CandidateRecord() {}

    public CandidateRecord(String name, String email, String phone, int score, String aiFeedback, byte[] fileData) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.score = score;
        this.aiFeedback = aiFeedback;
        this.fileData = fileData;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAiFeedback() { return aiFeedback; }
    public void setAiFeedback(String aiFeedback) { this.aiFeedback = aiFeedback; }
    public byte[] getFileData() { return fileData; }
    public void setFileData(byte[] fileData) { this.fileData = fileData; }
}