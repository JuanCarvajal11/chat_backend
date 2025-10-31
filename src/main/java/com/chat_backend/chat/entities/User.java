package com.chat_backend.chat.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;  // ID interno del microservicio

    @Column(unique = true)
    private Long mainSystemId;  // ID del sistema principal

    private String name;

    @Column(unique = true)
    private String email;

    private String status;

    private LocalDateTime lastSeenAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "user")
    private List<Message> messages;

    @OneToMany(mappedBy = "user")
    private List<ChatUser> chatUsers;

    @OneToMany(mappedBy = "user")
    private List<MessageRead> messageReads;

    @OneToMany(mappedBy = "user")
    private List<MessageDeletion> messageDeletions;

    @OneToMany(mappedBy = "user")
    private List<Notification> notifications;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}