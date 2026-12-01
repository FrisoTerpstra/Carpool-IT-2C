package com.nhlstenden.carpool;

// Return only the local user ID and contact fields the frontend needs.
public class CurrentUserResponse
{
    private final Long id;
    private final String name;
    private final String email;

    public CurrentUserResponse(CarpoolUser user)
    {
        this.id = user.getId();
        this.name = user.getName();
        this.email = user.getEmail();
    }

    public Long getId()
    {
        return this.id;
    }

    public String getName()
    {
        return this.name;
    }

    public String getEmail()
    {
        return this.email;
    }
}