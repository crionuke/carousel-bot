package carouselbot.task;

import carouselbot.message.Message;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.AccessLevel;
import lombok.Getter;

import java.time.Instant;

@Entity
@Getter
public class Task {

    public enum Status {
        WAITING, IN_WORK, DONE, FAILED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, unique = true)
    private Message message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Getter(AccessLevel.NONE)
    private String title;

    private String reason;

    @Column(nullable = false)
    private boolean charged;

    private Instant takenAt;

    private Instant finishedAt;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected Task() {
    }

    public Task(final Message message, final boolean charged) {
        this.message = message;
        this.status = Status.WAITING;
        this.charged = charged;
    }

    public String getTitle() {
        return Title.of(title, message.getText());
    }

    void take() {
        status = Status.IN_WORK;
        takenAt = Instant.now();
    }

    void complete(final String title) {
        finish(Status.DONE, null);
        this.title = title;
    }

    void fail(final String reason) {
        finish(Status.FAILED, reason);
    }

    private void finish(final Status outcome, final String reason) {
        if (status != Status.IN_WORK) {
            throw new IllegalStateException("Task %d is %s, not %s".formatted(id, status, Status.IN_WORK));
        }
        status = outcome;
        this.reason = reason;
        finishedAt = Instant.now();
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
