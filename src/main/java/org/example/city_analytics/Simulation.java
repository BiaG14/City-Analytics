package org.example.city_analytics;

import javafx.application.Application;

public class Simulation {
    public static void main(String[] args) {

        new Thread(() -> {
            Application.launch(CityDashboardUI.class);
        }).start();

        try {
            Thread.sleep(6000);
        }catch (InterruptedException e){
            e.printStackTrace();
        }

        startComponent(() -> {
            try {
                SpeedCamera.main(new String[]{"S01", "Cetate"});
            }catch (Exception e) {
                e.printStackTrace();
            }
        }, "SpeedCam-Cetate");

        startComponent(() -> {
            try {
                SpeedCamera.main(new String[]{"S02", "Aradului"});
            }catch (Exception e) {
                e.printStackTrace();
            }
        }, "SpeedCam-Aradului");


        startComponent(() -> {
            try {
                PublicSurveillanceCamera.main(new String[]{"P01", "Iosefin"});
            }catch (Exception e) {
                e.printStackTrace();
            }
        }, "Surveillance-Iosefin");

        startComponent(() -> {
            try {
                PublicSurveillanceCamera.main(new String[]{"P01", "Fabric"});
            }catch (Exception e) {
                e.printStackTrace();
            }
        }, "Surveillance-Fabric");

        startComponent(() -> {
            try {
                TrafficCamera.main(new String[]{"T01", "Complex"});
            }catch (Exception e) {
                e.printStackTrace();
            }
        }, "Traffic-Complex");

        startComponent(() -> {
            try {
                TrafficCamera.main(new String[]{"T02", "Aradului"});
            }catch (Exception e) {
                e.printStackTrace();
            }
        }, "Traffic-Aradului");

        // 3. Putem porni și Statisticile în consolă
        /*startComponent(() -> {
            try { CityInformationDash.main(new String[]{}); } catch (Exception e) {}
        }, "Stats-Engine");*/
    }

    private static void startComponent(Runnable task, String name) {
        Thread t = new Thread(task);
        t.setName(name);
        t.start();
        System.out.println("Started: " + name);
    }
}
