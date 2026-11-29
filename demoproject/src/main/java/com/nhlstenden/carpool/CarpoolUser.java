package com.nhlstenden.carpool;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class CarpoolUser
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Keep the team's column name. In development it contains Keycloak's subject.
    @Column(name = "microsoft_id", nullable = false, unique = true)
    private String microsoftId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    protected CarpoolUser()
    {
        // JPA needs a no-argument constructor to load database rows.
    }

    public CarpoolUser(String microsoftId, String name, String email)
    {
        this.microsoftId = microsoftId;
        this.name = name;
        this.email = email;
    }

    public Long getId()
    {
        return this.id;
    }

    public String getMicrosoftId()
    {
        return this.microsoftId;
    }

    public String getName()
    {
        return this.name;
    }

    public String getEmail()
    {
        return this.email;
    }

    public void updateProfile(String name, String email)
    {
        this.name = name;
        this.email = email;
    }
}