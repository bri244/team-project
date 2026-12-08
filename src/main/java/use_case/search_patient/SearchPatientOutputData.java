package use_case.search_patient;

import entity.Patient;

import java.util.List;

public class SearchPatientOutputData {
    private final List<Patient> patients;
    private final String searchQuery;

    public SearchPatientOutputData(List<Patient> patients, String searchQuery) {
        this.patients = patients;
        this.searchQuery = searchQuery;
    }

    public List<Patient> getPatients() {
        return this.patients;
    }

    public String getSearchQuery() {
        return this.searchQuery;
    }
}