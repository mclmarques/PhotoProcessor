package com.mcldev;

import com.mcldev.ui.screens.MainUi;
import javafx.application.Application;
import oshi.SystemInfo;
import oshi.hardware.HardwareAbstractionLayer;

import javax.swing.JOptionPane;
import javax.swing.UIManager;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    private static final long ONE_GB = 1024L * 1024L * 1024L;

    public static void main(String[] args) {
        if(startup()) {
            Application.launch(MainUi.class, args);
        }
        else {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("[ERROR] Not possible to apply native UX. Reverting to legacy styling");
            }

            String title = "Startup faulT";
            String message = "This system doesn't meet the minimum requirements to run the app. Proceeding can elad into unexpected behaviour (crashing or not behaving as it should)\n" +
                    "Do you with to open the app anyways(not recommended)?";

            int response = JOptionPane.showConfirmDialog(
                    null,
                    message,
                    title,
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (response == JOptionPane.NO_OPTION || response == JOptionPane.CLOSED_OPTION) {
                System.err.println("[ERROR] Exiting as the minimum requirements are not met!");
                return;
            } else {
                Application.launch(MainUi.class, args);
            }
        }
    }

    private static boolean startup() {
        System.out.println("--- Checking System Requirements ---");

        // Initialize OSHI
        SystemInfo si = new SystemInfo();
        HardwareAbstractionLayer hardware = si.getHardware();

        // --- 1. Check CPU Threads ---
        // Requirements: At least 8 threads
        int logicalCores = hardware.getProcessor().getLogicalProcessorCount();
        boolean cpuPass = logicalCores >= 8;

        if (cpuPass) {
            System.out.println("[OK] CPU Threads: " + logicalCores + " (Required: 8)");
        } else {
            System.err.println("[FAIL] CPU Threads: " + logicalCores + " (Required: 8)");
        }

        // --- 2. Check Memory ---
        // Requirements: 12GB Total OR 8GB Free
        long totalMemory = hardware.getMemory().getTotal();
        long availableMemory = hardware.getMemory().getAvailable();

        boolean totalRamPass = totalMemory >= (12 * ONE_GB);
        boolean freeRamPass = availableMemory >= (8 * ONE_GB);

        // The condition is OR: either one is sufficient
        boolean memoryPass = totalRamPass || freeRamPass;

        if (memoryPass) {
            System.out.printf("[OK] Memory Check Passed. (Total: %.2f GB, Free: %.2f GB)%n",
                    (double)totalMemory / ONE_GB, (double)availableMemory / ONE_GB);
        } else {
            System.err.println("[FAIL] Memory Insufficient.");
            System.err.printf("   - Total: %.2f GB (Required: 12 GB)%n", (double)totalMemory / ONE_GB);
            System.err.printf("   - Free:  %.2f GB (Required: 8 GB)%n", (double)availableMemory / ONE_GB);
        }

        // Final Result
        return cpuPass && memoryPass;
    }

}

