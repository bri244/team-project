package interface_adapter.search_patient;

import entity.Patient;

import java.util.ArrayList;
import java.util.List;

public class SearchPatientState {
    private String username;

    private List<Patient> patients = new ArrayList<>();
    private String searchQuery = "";
    private String userError = null;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<Patient> getPatients() {
        return patients;
    }

    public void setPatients(List<Patient> patients) {
        this.patients = patients;
    }

    public String getSearchQuery() {
        return searchQuery;
    }

    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery;
    }

    public String getUserError() {
        return userError;
    }

    public void setUserError(String userError) {
        this.userError = userError;
    }
}
