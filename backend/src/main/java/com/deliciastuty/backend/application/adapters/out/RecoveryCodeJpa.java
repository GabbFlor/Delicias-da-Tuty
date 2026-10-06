package com.deliciastuty.backend.application.adapters.out;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RecoveryCodeJpa extends JpaRepository<RecoveryCodeEntity, String> {

    @Modifying
    @Query("DELETE FROM RecoveryCodeEntity r WHERE r.user.id = :userId")
    void deleteAllByUserId(@Param("userId") String userId);
}
