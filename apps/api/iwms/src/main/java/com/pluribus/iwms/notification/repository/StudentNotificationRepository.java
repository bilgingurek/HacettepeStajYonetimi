package com.pluribus.iwms.notification.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pluribus.iwms.notification.domain.StudentNotification;

public interface StudentNotificationRepository extends JpaRepository<StudentNotification, Long> {

    @Query("""
            SELECT sn
            FROM StudentNotification sn
            JOIN FETCH sn.recipientUser
            JOIN FETCH sn.createdBy
            WHERE sn.recipientUser.id = :recipientId
            ORDER BY sn.createdAt DESC
            """)
    List<StudentNotification> findAllForRecipient(@Param("recipientId") Long recipientId);

    @Query("""
            SELECT sn
            FROM StudentNotification sn
            JOIN FETCH sn.recipientUser
            JOIN FETCH sn.createdBy
            WHERE sn.id = :notificationId
              AND sn.recipientUser.id = :recipientId
            """)
    Optional<StudentNotification> findForRecipientById(
            @Param("notificationId") Long notificationId,
            @Param("recipientId") Long recipientId);

    @Query("""
            SELECT sn
            FROM StudentNotification sn
            JOIN FETCH sn.recipientUser
            JOIN FETCH sn.createdBy
            WHERE sn.createdBy.id = :creatorId
            ORDER BY sn.createdAt DESC, sn.id DESC
            """)
    List<StudentNotification> findAllCreatedBy(@Param("creatorId") Long creatorId);

    @Query("""
            SELECT sn
            FROM StudentNotification sn
            JOIN FETCH sn.recipientUser
            JOIN FETCH sn.createdBy
            WHERE sn.dispatchGroupId = :dispatchGroupId
              AND sn.createdBy.id = :creatorId
            ORDER BY sn.createdAt DESC, sn.id DESC
            """)
    List<StudentNotification> findAllForDispatchGroupAndCreator(
            @Param("dispatchGroupId") String dispatchGroupId,
            @Param("creatorId") Long creatorId);
}
