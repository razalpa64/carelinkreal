package com.carelink.service;

import com.carelink.dao.MedicalRecordDAO;
import com.carelink.model.MedicalRecord;
import com.carelink.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

public class MedicalRecordService {
    private final MedicalRecordDAO recordDAO;

    public MedicalRecordService() {
        this.recordDAO = new MedicalRecordDAO();
    }

    public MedicalRecord addRecord(MedicalRecord record) throws SQLException {
        if (!ValidationUtil.isNotEmpty(record.getTitle())) {
            throw new IllegalArgumentException("Record title is required.");
        }
        if (!ValidationUtil.isNotEmpty(record.getRecordType())) {
            throw new IllegalArgumentException("Record type is required.");
        }
        if (record.getRecordDate() == null) {
            throw new IllegalArgumentException("Record date is required.");
        }

        return recordDAO.createRecord(record);
    }

    public boolean updateRecord(MedicalRecord record) throws SQLException {
        if (!ValidationUtil.isNotEmpty(record.getTitle())) {
            throw new IllegalArgumentException("Record title is required.");
        }
        return recordDAO.updateRecord(record);
    }

    public boolean deleteRecord(int recordId) throws SQLException {
        return recordDAO.deleteRecord(recordId);
    }

    public List<MedicalRecord> getRecordsByPatient(int patientId) throws SQLException {
        return recordDAO.findByPatientId(patientId);
    }

    public List<MedicalRecord> searchRecords(int patientId, String query) throws SQLException {
        if (!ValidationUtil.isNotEmpty(query)) {
            return getRecordsByPatient(patientId);
        }
        return recordDAO.searchRecords(patientId, query.trim());
    }
}
