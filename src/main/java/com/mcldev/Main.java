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
        final long ONE_GB = 1024L * 1024L * 1024L;

        System.out.println("--- System check ---");
        SystemInfo systemInfo = new SystemInfo();
        HardwareAbstractionLayer hal = systemInfo.getHardware();

        // check thread count
        int threadCount = hal.getProcessor().getLogicalProcessorCount();
        System.out.println("Hilos de CPU detectados: " + threadCount);

        if (threadCount < 8) {
            System.err.println("ERROR: Se requieren al menos 8 hilos de CPU.");
            return false;
        }

        // Check memory requirements
        long availableMemory = hal.getMemory().getAvailable();
        long totalMemory = hal.getMemory().getTotal();

        // Convertimos a GB solo para mostrar en el log (opcional, ayuda a leer)
        System.out.println("Memoria Disponible: " + (availableMemory / ONE_GB) + " GB");
        System.out.println("Memoria Total: " + (totalMemory / ONE_GB) + " GB");

        // Lógica:
        // Opción A: Tenemos al menos 8 GB libres AHORA MISMO.
        boolean hasEnoughFreeMemory = availableMemory >= (8 * ONE_GB);

        // Opción B: La máquina es potente (12 GB o más en total), aunque esté ocupada ahora.
        boolean hasEnoughTotalMemory = totalMemory >= (12 * ONE_GB);

        // Si NO se cumple ni A ni B, fallamos.
        if (!(hasEnoughFreeMemory || hasEnoughTotalMemory)) {
            System.err.println("ERROR: Memoria insuficiente. Se requieren 8GB libres o 12GB totales.");
            return false;
        }

        System.out.println("--- Checks pass. Starting! ---");
        return true;
    }

}

