package carouselbot.servicemessage;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Getter;

import java.time.Instant;

@Entity
@Getter
public class ServiceMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private long chatId;

    @Column(nullable = false)
    private long telegramMessageId;

    @Column(nullable = false)
    private Instant deleteAt;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected ServiceMessage() {
    }

    public ServiceMessage(final long chatId, final long telegramMessageId, final Instant deleteAt) {
        this.chatId = chatId;
        this.telegramMessageId = telegramMessageId;
        this.deleteAt = deleteAt;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}
