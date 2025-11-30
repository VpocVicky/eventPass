package com.eventqr;

public class Main {
    public static void main(String[] args) {
        System.out.println("Event QR System Started...");
        EventService service = new EventService();
        service.registerUser("Vicky", "vicky@example.com");
    }
}
