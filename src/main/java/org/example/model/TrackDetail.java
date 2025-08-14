package org.example.model;

import jakarta.persistence.*;



@Entity
@Table(name = "track_details")
public class TrackDetail {
    @Id
    @Column(name = "track_id")
    private Integer id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "track_id")
    private Track track;

    @Column(name = "length")
    private String length;

    @Column(name = "bpm")
    private Double bpm;

    @Column(name = "key", length = 10)
    private String key;

    @Column(name = "file")
    private byte[] file;

    @Column(name = "title")
    private String title;

    @Column(name = "price")
    private Double price;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Track getTrack() {
        return track;
    }

    public void setTrack(Track track) {
        this.track = track;
    }

    public String getLength() {
        return length;
    }

    public void setLength(String length) {
        this.length = length;
    }

    public Double getBpm() {
        return bpm;
    }

    public void setBpm(Double bpm) {
        this.bpm = bpm;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public byte[] getFile() {
        return file;
    }

    public void setFile(byte[] file) {
        this.file = file;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}