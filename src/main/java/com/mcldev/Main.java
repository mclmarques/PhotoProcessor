package com.mcldev;

import com.mcldev.ui.screens.MainUi;
import javafx.application.Application;
import javax.swing.JOptionPane;
import javax.swing.UIManager;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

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
        //TODO: implement startup mehtod
        return true;
    }

}

