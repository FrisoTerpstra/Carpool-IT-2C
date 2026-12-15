package com.nhlstenden.carpool.repository;

import java.util.Optional;

import com.nhlstenden.carpool.CarpoolUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarpoolUserRepository extends JpaRepository<CarpoolUser, Long>
{
    Optional<CarpoolUser> findByMicrosoftId(String microsoftId);
}