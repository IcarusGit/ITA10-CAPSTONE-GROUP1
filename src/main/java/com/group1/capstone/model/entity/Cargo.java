package com.group1.capstone.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import org.apache.kafka.common.metrics.Stat;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "cargo")
public class Cargo {
   @Id
   @Column(name = "id", nullable = false)
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private int id;

   @Column(name = "name", nullable = false, length = 50)
   private String name;

   @Column(name = "descriptions", length = 254)
   private String descriptions;

   @Column(name = "weight", nullable = false)
   private float weight;

   @ManyToOne(fetch = FetchType.EAGER)
   @JoinColumn(name = "status_id", nullable = false, referencedColumnName = "id")
   private Status status;

   @ManyToOne(fetch = FetchType.EAGER)
   @JoinColumn(name = "origin", nullable = false, referencedColumnName = "port_code")
   private Port origin;

   @ManyToOne(fetch = FetchType.EAGER)
   @JoinColumn(name = "destination", nullable = false, referencedColumnName = "port_code")
   private Port destination;

   @ManyToOne(fetch = FetchType.EAGER)
   @JoinColumn(name = "shipper", nullable = false, referencedColumnName = "id")
   private User shipper;

   @ManyToOne(fetch = FetchType.EAGER)
   @JoinColumn(name = "consignee", nullable = false, referencedColumnName = "id")
   private User consignee;

   @OneToMany(
           fetch = FetchType.EAGER,
           cascade = {CascadeType.ALL},
           orphanRemoval = true,
           mappedBy = "cargo"
   )
   @JsonIgnore
   private List<TrackingEvent > trackingEvents = new ArrayList<>();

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
