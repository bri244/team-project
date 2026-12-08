package use_case.search_patient;

/**
 * Input data for the SearchPatient Use Case.
 */
public class SearchPatientInputData {

    private final String doctorUsername;
    private final String searchQuery;

    public SearchPatientInputData(String doctorUsername, String searchQuery) {
        this.doctorUsername = doctorUsername;
        this.searchQuery = searchQuery;
    }

    String getDoctorUsername() {
        return doctorUsername;
    }

    String getSearchQuery() {
        return searchQuery;
    }
}