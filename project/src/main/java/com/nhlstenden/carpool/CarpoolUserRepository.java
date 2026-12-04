package com.nhlstenden.carpool;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CarpoolUserRepository extends JpaRepository<CarpoolUser, Long>
{
    Optional<CarpoolUser> findByMicrosoftId(String microsoftId);
}