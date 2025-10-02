package com.zosh.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Poll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String question;

    private Long createdById;

    @JsonFormat(pattern = "dd-MM-yyyy HH:mm")
    private LocalDateTime createdAt = LocalDateTime.now();
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm")
    private LocalDateTime expiryDate; // optional
    private boolean global; // ✅ true = visible org-wide, false = project-level only

    @ManyToOne
    @JsonIgnore
    private Project project; // relevant only if global=false


    @OneToMany(mappedBy = "poll", cascade = CascadeType.ALL, orphanRemoval = true)

    private List<PollOption> options = new ArrayList<>();

    private String status;
}