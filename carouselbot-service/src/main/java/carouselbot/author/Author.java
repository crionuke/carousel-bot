package carouselbot.author;

import carouselbot.telegram.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Getter;

import java.time.Instant;
import java.util.Objects;

@Entity
@Getter
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private long telegramId;

    @Column(nullable = false)
    private long chatId;

    private String username;

    private String firstName;

    private String lastName;

    private String languageCode;

    @Column(nullable = false)
    private int balance;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected Author() {
    }

    public Author(final User from, final long chatId, final int balance) {
        this.telegramId = from.id();
        this.chatId = chatId;
        this.balance = balance;
        refreshProfile(from);
    }

    boolean refreshProfile(final User from) {
        final var changed = !Objects.equals(username, from.username())
                || !Objects.equals(firstName, from.firstName())
                || !Objects.equals(lastName, from.lastName())
                || !Objects.equals(languageCode, from.languageCode());
        username = from.username();
        firstName = from.firstName();
        lastName = from.lastName();
        languageCode = from.languageCode();
        return changed;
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
