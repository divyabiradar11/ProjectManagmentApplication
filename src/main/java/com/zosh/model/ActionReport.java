package com.zosh.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActionReport {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private LocalDate reportDate = LocalDate.now();

    @Column(columnDefinition = "TEXT")
    private String toDo;

    @Column(columnDefinition = "TEXT")
    private String inProgress;

    @Column(columnDefinition = "TEXT")
    private String blockers;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;  // Each report belongs to a User
}
