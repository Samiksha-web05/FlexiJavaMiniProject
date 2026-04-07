package com.turf;

import java.util.Scanner;

import com.turf.service.BookingService;

public class AppLauncher {
    public static void main(String[] args) {
    	Scanner sc = new Scanner(System.in);

        System.out.println("Choose Mode:");
        System.out.println("1. Console UI");
        System.out.println("2. Swing UI");
        System.out.print("Enter choice: ");

        int choice = sc.nextInt();

        if (choice == 2) {
            MainUi.main(args);   // GUI
        } else {
            BookingService service = new BookingService();
            new Main(service, sc).show();   // Console
        }
    }
} 