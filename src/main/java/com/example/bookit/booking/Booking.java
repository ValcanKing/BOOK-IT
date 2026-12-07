package com.example.bookit.booking;

import java.time.Instant;

import com.example.bookit.space.Space;
import com.example.bookit.user.AppUser;

import jakarta.persistence.*;

@Entity
@Table(name="booking")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="space_id")
    private Space space;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="user_id")
    private AppUser user;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private int attendees;

    @Column(name="start_time",nullable = false)
    private Instant startTime;

    @Column(name="end_time",nullable = false)
    private Instant endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus bookingStatus;

    @Column(name="created_at",nullable = false,updatable = false)
    private Instant createdAt;

    @Version
    private Long version;

    protected Booking() {}
    public Booking(Space space, AppUser user, String title, int attendees, Instant startTime, Instant endTime) {
        this.space = space;
        this.user = user;
        this.title = title;
        this.attendees = attendees;
        this.startTime = startTime;
        this.endTime = endTime;
        this.bookingStatus = BookingStatus.CONFIRED;
        this.createdAt = Instant.now();
    }

    public void cancel() {
        this.bookingStatus = BookingStatus.CANCELLED;
    }

    public boolean isOwnedBy(Long userId) {
        return user.getId().equals(userId);
    }

    public Long getId() {
        return id;
    }

    public Space getSpace() {
        return space;
    }

    public AppUser getUser() {
        return user;
    }

    public String getTitle() {
        return title;
    }

    public int getAttendees() {
        return attendees;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public BookingStatus getStatus() {
        return bookingStatus;
    }

    public Long getVersion() {
        return version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }


}
