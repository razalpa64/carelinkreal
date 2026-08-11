package com.carelink;
 
public class TestRunner {
    public static void main(String[] args) {
        CareLinkTest test = new CareLinkTest();
        int passed = 0;
        int failed = 0;
 
        System.out.println("Starting CareLink Test Runner...");
 
        try {
            test.testPasswordHashing();
            System.out.println("• testPasswordHashing: PASSED");
            passed++;
        } catch (Throwable e) {
            System.err.println("• testPasswordHashing: FAILED");
            e.printStackTrace();
            failed++;
        }
 
        try {
            test.testPasswordHashingEmpty();
            System.out.println("• testPasswordHashingEmpty: PASSED");
            passed++;
        } catch (Throwable e) {
            System.err.println("• testPasswordHashingEmpty: FAILED");
            e.printStackTrace();
            failed++;
        }
 
        try {
            test.testEmailValidation();
            System.out.println("• testEmailValidation: PASSED");
            passed++;
        } catch (Throwable e) {
            System.err.println("• testEmailValidation: FAILED");
            e.printStackTrace();
            failed++;
        }
 
        try {
            test.testPhoneValidation();
            System.out.println("• testPhoneValidation: PASSED");
            passed++;
        } catch (Throwable e) {
            System.err.println("• testPhoneValidation: FAILED");
            e.printStackTrace();
            failed++;
        }
 
        try {
            test.testDateRangeValidation();
            System.out.println("• testDateRangeValidation: PASSED");
            passed++;
        } catch (Throwable e) {
            System.err.println("• testDateRangeValidation: FAILED");
            e.printStackTrace();
            failed++;
        }
 
        try {
            test.testMedicineStockAlert();
            System.out.println("• testMedicineStockAlert: PASSED");
            passed++;
        } catch (Throwable e) {
            System.err.println("• testMedicineStockAlert: FAILED");
            e.printStackTrace();
            failed++;
        }
 
        try {
            test.testMedicineExpiration();
            System.out.println("• testMedicineExpiration: PASSED");
            passed++;
        } catch (Throwable e) {
            System.err.println("• testMedicineExpiration: FAILED");
            e.printStackTrace();
            failed++;
        }
 
        try {
            test.testQrGenerationImage();
            System.out.println("• testQrGenerationImage: PASSED");
            passed++;
        } catch (Throwable e) {
            System.err.println("• testQrGenerationImage: FAILED");
            e.printStackTrace();
            failed++;
        }
 
        System.out.println("\n=== CARELINK TEST RUN SUMMARY ===");
        System.out.println("Total tests: " + (passed + failed));
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
 
        if (failed > 0) {
            System.err.println("STATUS: SOME TESTS FAILED.");
            System.exit(1);
        } else {
            System.out.println("STATUS: ALL TESTS PASSED SUCCESSFULLY!");
            System.exit(0);
        }
    }
}
