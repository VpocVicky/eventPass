package com.eventqr;

public class EventService {

    public void registerUser(String name, String email){
        System.out.println("User Registered:");
        System.out.println("Name: " + name);
        System.out.println("Email: " + email);
        System.out.println("QR Code Generated Successfully!");
    }
}
