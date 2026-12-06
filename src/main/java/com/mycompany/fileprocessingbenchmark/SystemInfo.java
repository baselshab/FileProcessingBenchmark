/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.fileprocessingbenchmark;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class SystemInfo {

    public static void main(String[] args) {
        printSystemInfo();
    }

    public static void printSystemInfo() {

        Runtime runtime = Runtime.getRuntime();

        System.out.println("\n========== SYSTEM INFORMATION ==========");

        // Operating System
        System.out.println("Operating System: "
                + System.getProperty("os.name") + " "
                + System.getProperty("os.version"));

        // Java Version
        System.out.println("Java Version: "
                + System.getProperty("java.version"));

        // CPU Name
        System.out.println("CPU Name: "
                + getCommandOutput("wmic cpu get name"));

        // Physical Cores
        System.out.println("Physical CPU Cores: "
                + getCommandOutput("wmic cpu get NumberOfCores"));

        // Logical Processors
        System.out.println("Logical Processors: "
                + getCommandOutput("wmic cpu get NumberOfLogicalProcessors"));

        // Available Processors to Java
        System.out.println("Available Processors (JVM): "
                + runtime.availableProcessors());

        // Total RAM
        String ram = getCommandOutput(
                "wmic computersystem get TotalPhysicalMemory");

        try {
            long ramBytes = Long.parseLong(
                    ram.replaceAll("[^0-9]", ""));

            System.out.printf("Total RAM: %.2f GB%n",
                    ramBytes / (1024.0 * 1024 * 1024));

        } catch (Exception e) {
            System.out.println("Total RAM: Not available");
        }

        // JVM Memory
        System.out.printf("JVM Max Memory: %.2f GB%n",
                runtime.maxMemory() / (1024.0 * 1024 * 1024));

        System.out.printf("JVM Used Memory: %.2f MB%n",
                (runtime.totalMemory() - runtime.freeMemory())
                / (1024.0 * 1024));

        // Storage Information
        System.out.println("\nStorage Information:");

        System.out.println(getCommandOutput(
                "wmic diskdrive get Model,MediaType,Size"));

        System.out.println("========================================\n");
    }

    private static String getCommandOutput(String command) {

        StringBuilder output = new StringBuilder();

        try {
            Process process = Runtime.getRuntime().exec(command);

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()));

            String line;

            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    output.append(line.trim()).append(" ");
                }
            }

            process.waitFor();

        } catch (Exception e) {
            return "Not available";
        }

        return output.toString().trim();
    }
}
