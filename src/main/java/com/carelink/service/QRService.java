package com.carelink.service;

import com.carelink.dao.PatientDAO;
import com.carelink.dao.PatientQRDAO;
import com.carelink.model.PatientQR;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Optional;

public class QRService {
    private final PatientQRDAO qrDAO;
    private final PatientDAO patientDAO;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    public QRService() {
        this.qrDAO = new PatientQRDAO();
        this.patientDAO = new PatientDAO();
    }

    public PatientQR getOrCreateQRForPatient(int patientId) throws SQLException {
        Optional<PatientQR> existingOpt = qrDAO.findByPatientId(patientId);
        if (existingOpt.isPresent()) {
            return existingOpt.get();
        }
        String newToken = generateToken();
        PatientQR qr = new PatientQR(0, patientId, newToken, true);
        return qrDAO.saveOrUpdateQR(qr);
    }

    public PatientQR regenerateQR(int patientId) throws SQLException {
        String newToken = generateToken();
        PatientQR qr = new PatientQR(0, patientId, newToken, true);
        return qrDAO.saveOrUpdateQR(qr);
    }

    public Image generateQRImage(String content, int width, int height) throws Exception {
        QRCodeWriter writer = new QRCodeWriter();
        BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, width, height);

        WritableImage writableImage = new WritableImage(width, height);
        PixelWriter pixelWriter = writableImage.getPixelWriter();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                boolean bit = bitMatrix.get(x, y);
                pixelWriter.setColor(x, y, bit ? Color.BLACK : Color.WHITE);
            }
        }
        return writableImage;
    }

    public Optional<PatientQR> resolveToken(String token) throws SQLException {
        if (token == null || token.isBlank()) return Optional.empty();
        return qrDAO.findByToken(token.trim());
    }

    public boolean updatePrivacySettings(PatientQR qr) throws SQLException {
        return qrDAO.updatePrivacySettings(qr);
    }

    private String generateToken() {
        StringBuilder sb = new StringBuilder("CARELINK-");
        for (int i = 0; i < 7; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        sb.append("-");
        for (int i = 0; i < 5; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return sb.toString();
    }
}
