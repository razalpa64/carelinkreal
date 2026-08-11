package com.carelink;
 
import com.carelink.model.Medicine;
import com.carelink.util.PasswordUtil;
import com.carelink.util.ValidationUtil;
import org.junit.jupiter.api.Test;
 
import java.time.LocalDate;
 
import static org.junit.jupiter.api.Assertions.*;
 
public class CareLinkTest {
 
    @Test
    public void testPasswordHashing() {
        String password = "mySecurePassword123";
        String hash = PasswordUtil.hashPassword(password);
        assertNotNull(hash);
        assertNotEquals(password, hash);
        assertTrue(PasswordUtil.verifyPassword(password, hash));
        assertFalse(PasswordUtil.verifyPassword("wrongPassword", hash));
    }
 
    @Test
    public void testPasswordHashingEmpty() {
        assertThrows(IllegalArgumentException.class, () -> {
            PasswordUtil.hashPassword("");
        });
    }
 
    @Test
    public void testEmailValidation() {
        assertTrue(ValidationUtil.isValidEmail("test@example.com"));
        assertTrue(ValidationUtil.isValidEmail("user.name+tag@sub.domain.co"));
        assertFalse(ValidationUtil.isValidEmail("invalid-email"));
        assertFalse(ValidationUtil.isValidEmail("test@"));
        assertFalse(ValidationUtil.isValidEmail("@example.com"));
        assertFalse(ValidationUtil.isValidEmail(null));
    }
 
    @Test
    public void testPhoneValidation() {
        assertTrue(ValidationUtil.isValidPhone("+1234567890"));
        assertTrue(ValidationUtil.isValidPhone("0987654321"));
        assertFalse(ValidationUtil.isValidPhone("abc12345"));
        assertFalse(ValidationUtil.isValidPhone("12"));
    }
 
    @Test
    public void testDateRangeValidation() {
        LocalDate start = LocalDate.of(2026, 1, 1);
        LocalDate endOk = LocalDate.of(2026, 12, 31);
        LocalDate endFail = LocalDate.of(2025, 12, 31);
 
        assertTrue(ValidationUtil.isValidDateRange(start, endOk));
        assertTrue(ValidationUtil.isValidDateRange(start, null));
        assertFalse(ValidationUtil.isValidDateRange(start, endFail));
    }
 
    @Test
    public void testMedicineStockAlert() {
        Medicine medicine = new Medicine();
        medicine.setQuantity(10);
        medicine.setRefillThreshold(5);
 
        assertFalse(medicine.isLowStock());
 
        medicine.setQuantity(5);
        assertTrue(medicine.isLowStock());
 
        medicine.setQuantity(3);
        assertTrue(medicine.isLowStock());
    }
 
    @Test
    public void testMedicineExpiration() {
        Medicine medicine = new Medicine();
        
        medicine.setEndDate(null);
        assertFalse(medicine.isExpired());
 
        medicine.setEndDate(LocalDate.now().plusDays(10));
        assertFalse(medicine.isExpired());
 
        medicine.setEndDate(LocalDate.now().minusDays(1));
        assertTrue(medicine.isExpired());
    }

    @Test
    public void testQrGenerationImage() throws Exception {
        com.google.zxing.qrcode.QRCodeWriter writer = new com.google.zxing.qrcode.QRCodeWriter();
        com.google.zxing.common.BitMatrix bitMatrix = writer.encode("CARELINK-8F42A91-X7K29", com.google.zxing.BarcodeFormat.QR_CODE, 200, 200);
        java.awt.image.BufferedImage img = com.google.zxing.client.j2se.MatrixToImageWriter.toBufferedImage(bitMatrix);
        java.io.File file = new java.io.File("qr_test.png");
        javax.imageio.ImageIO.write(img, "png", file);
        assertTrue(file.exists());
    }
}
