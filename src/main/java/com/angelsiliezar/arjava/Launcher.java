package com.angelsiliezar.arjava;

import nu.pattern.OpenCV;

import static javafx.application.Application.launch;

public class Launcher {

    public static void main(String[] args) {
        OpenCV.loadLocally();
        ARJava.startApplication(args);
    }
}
