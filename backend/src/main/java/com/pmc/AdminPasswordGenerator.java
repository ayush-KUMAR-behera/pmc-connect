
package com.pmc;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class AdminPasswordGenerator {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

//        String password = "Admin1234";
//        System.out.println(encoder.encode(password));
        System.out.println("Teacher 1: " + encoder.encode("teacher1"));
        System.out.println("Teacher 2: " + encoder.encode("teacher2"));
    }
}
