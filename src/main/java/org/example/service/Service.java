package org.example.service;

import org.example.model.*;
import org.example.utils.Observable;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.time.Instant;
import java.util.List;

public class Service extends Observable {
    private final SessionFactory sessionFactory;

    public Service(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public User getUserByEmail(String email) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM User WHERE email = :email", User.class)
                    .setParameter("email", email)
                    .uniqueResult();
        }
    }

    public User findProducerByUsername(String username) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM User WHERE username = :username", User.class)
                    .setParameter("username", username)
                    .uniqueResult();
        }
    }


    public List<Track> getTracksByProducer(User producer) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "FROM Track t WHERE t.producer.id = :producerId", Track.class)
                    .setParameter("producerId", producer.getId())
                    .getResultList();
        }
    }

    public void addTrackWithDetails(Track track, TrackDetail detail) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();

            session.persist(track);
            detail.setTrack(track);
            session.persist(detail);

            tx.commit();
        }
        notifyObservers("trackAdded", track);
    }

    public void deleteTrack(Track track) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();


            TrackDetail detail = session.get(TrackDetail.class, track.getId());
            if (detail != null) {
                session.remove(detail);
            }


            Track persistentTrack = session.get(Track.class, track.getId());
            if (persistentTrack != null) {
                session.remove(persistentTrack);
            }

            tx.commit();

        }
        notifyObservers("trackDeleted", track);
    }

    public void updateTrack(Track track) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();

            session.merge(track.getTrackDetail());
            session.merge(track);

            tx.commit();
        }
        notifyObservers("trackUpdated", track);
    }

    public void buyTrack(Track track, User buyer) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();

            // Atasam Track-ul si User-ul la sesiune
            Track managedTrack = session.get(Track.class, track.getId());
            User managedBuyer = session.get(User.class, buyer.getId());

            Sell sell = new Sell();
            SellId sellId = new SellId();
            sellId.setTrackId(managedTrack.getId());
            sellId.setUserId(managedBuyer.getId());

            sell.setId(sellId);
            sell.setUser(managedBuyer);
            sell.setTrack(managedTrack);
            sell.setDate(java.time.Instant.now());

            session.persist(sell);

            // Update status la track
            managedTrack.setStatus(TrackStatus.PURCHASED);
            session.merge(managedTrack);

            tx.commit();

            notifyObservers("trackUpdated", managedTrack);
        }

    }

    public void updateUser(User user) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();

            User existingUser = session.find(User.class, user.getId());
            if (existingUser != null) {
                existingUser.setUsername(user.getUsername());
                existingUser.setDescription(user.getDescription());
                existingUser.setProfilePicture(user.getProfilePicture());

            }

            tx.commit();
        }
        notifyObservers("userUpdated", user);
    }



    public void createUser(User user) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(user);
            tx.commit();
        }
    }

    public void requestCollab(Track track, User artist) {
        try (Session session = sessionFactory.openSession()) {
            Collab existing = session.createQuery(
                            "FROM Collab c WHERE c.track.id = :trackId AND c.user.id = :userId", Collab.class)
                    .setParameter("trackId", track.getId())
                    .setParameter("userId", artist.getId())
                    .uniqueResult();

            if (existing != null) {
                throw new RuntimeException("You already requested a collab on this track.");
            }

            Transaction tx = session.beginTransaction();

            Track managedTrack = session.get(Track.class, track.getId());
            User managedArtist = session.get(User.class, artist.getId());

            Collab collab = new Collab();
            collab.setTrack(managedTrack);
            collab.setUser(managedArtist);
            collab.setStatus(CollabStatus.PENDING);
            collab.setDate(Instant.now());

            session.persist(collab);
            tx.commit();

            notifyObservers("collabRequested", collab);
        }
    }


    public List<Collab> getAllPendingCollabsForProducer(User producer) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "SELECT c FROM Collab c " +
                                    "JOIN FETCH c.user " +
                                    "JOIN FETCH c.track t " +
                                    "JOIN FETCH t.trackDetail " +
                                    "WHERE t.producer.id = :producerId AND c.status = :status", Collab.class)
                    .setParameter("producerId", producer.getId())
                    .setParameter("status", CollabStatus.PENDING)
                    .getResultList();
        }
    }


    public void updateCollabStatus(Collab collab, CollabStatus status) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();

            Collab managed = session.get(Collab.class, collab.getId());
            if (managed != null) {
                managed.setStatus(status);
                session.merge(managed);


                if (status == CollabStatus.ACCEPTED) {
                    Track affectedTrack = managed.getTrack();
                    affectedTrack.setStatus(TrackStatus.PURCHASED);
                    session.merge(affectedTrack);


                    notifyObservers("trackUpdated", affectedTrack);
                }
            }

            tx.commit();
        }
    }

    public boolean hasPendingCollab(Track track, User artist) {
        try (Session session = sessionFactory.openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(c) FROM Collab c WHERE c.track.id = :trackId AND c.user.id = :userId AND c.status = :status", Long.class)
                    .setParameter("trackId", track.getId())
                    .setParameter("userId", artist.getId())
                    .setParameter("status", CollabStatus.PENDING)
                    .uniqueResult();

            return count != null && count > 0;
        }
    }

}
