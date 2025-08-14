package org.example.model;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "tracks")
public class Track {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ColumnDefault("nextval('tracks_id_seq')")
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producer_id", nullable = false)
    private User producer;

    @OneToOne(mappedBy = "track", fetch = FetchType.LAZY)
    private TrackDetail trackDetail;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TrackStatus status;



    public TrackDetail getTrackDetail() {
        return trackDetail;
    }

    public void setTrackDetail(TrackDetail trackDetail) {
        this.trackDetail = trackDetail;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public User getProducer() {
        return producer;
    }

    public void setProducer(User producer) {
        this.producer = producer;
    }

    public TrackStatus getStatus() {
        return status;
    }

    public void setStatus(TrackStatus status) {
        this.status = status;
    }
}