package com.example.oncheck;

public class ResourceChecker {
    public static void main(String[] args) {
        String[] resources = {
                "/css/Background.css",
                "/css/Button.css",
                "/css/Logo-removebg-preview.png"
        };

        for (String res : resources) {
            if (ResourceChecker.class.getResource(res) != null) {
                System.out.println(res + " found!");
            } else {
                System.out.println(res + " NOT found!");
            }
        }
    }
}
