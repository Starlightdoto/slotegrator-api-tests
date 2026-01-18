package com.slotegrator.models;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PlayerCreation {
    @JsonProperty("currency_code")
    private String currencyCode;

    private String email;
    private String name;

    @JsonProperty("password_change")
    private String passwordChange;

    @JsonProperty("password_repeat")
    private String passwordRepeat;

    private String surname;
    private String username;

    public PlayerCreation(String currencyCode, String email, 
                          String name, String passwordChange, 
                          String passwordRepeat, String surname, String username) {
        this.currencyCode = currencyCode;
        this.email = email;
        this.name = name;
        this.passwordChange = passwordChange;
        this.passwordRepeat = passwordRepeat;
        this.surname = surname;
        this.username = username;
    }

    public String getCurrencyCode() { return currencyCode; }
    public String getEmail() { return email; }
    public String getName() { return name; }
    public String getPasswordChange() { return passwordChange; }
    public String getPasswordRepeat() { return passwordRepeat; }
    public String getSurname() { return surname; }
    public String getUsername() { return username; }
}