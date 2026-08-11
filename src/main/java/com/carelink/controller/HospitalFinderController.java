package com.carelink.controller;
 
import com.carelink.util.AlertUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
 
import java.net.URI;
 
public class HospitalFinderController {
 
    @FXML
    private void handleFindNearestHospitals(ActionEvent event) {
        try {
            String url = "https://www.google.com/maps/search/?api=1&query=hospitals+near+me";
            java.awt.Desktop.getDesktop().browse(new URI(url));
        } catch (Exception ex) {
            AlertUtil.showError("Maps Error", "Could not open Google Maps: " + ex.getMessage());
        }
    }
}
