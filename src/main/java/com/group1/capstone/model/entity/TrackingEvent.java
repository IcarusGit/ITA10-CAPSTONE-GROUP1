package com.group1.capstone.model.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.sql.Timestamp;

@Data
@Entity
@Table(name = "tracking_event")
public class TrackingEvent {
   @Id
   @Column(name = "id", nullable = false)
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private int id;

   @ManyToOne(fetch = FetchType.EAGER)
   @JoinColumn(name = "cargo_id", referencedColumnName = "id", nullable = false)
   private Cargo cargo;

   @OneToOne(fetch = FetchType.EAGER)
   @JoinColumn(name = "status_id", referencedColumnName = "id", nullable = false)
   private Status status;

   @Column(name = "created_at", nullable = false)
   private Timestamp createdAt;

   @Column(name = "updated_at", nullable = false)
   private Timestamp updatedAt;

   @PrePersist
   protected void onCreate() {
      Timestamp now = new Timestamp(System.currentTimeMillis());
      createdAt = now;
      updatedAt = now;
   }

   @PreUpdate
   protected void onUpdate() {
      updatedAt = new Timestamp(System.currentTimeMillis());
   }
}