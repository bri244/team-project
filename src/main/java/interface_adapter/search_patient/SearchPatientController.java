package interface_adapter.search_patient;

import use_case.search_patient.SearchPatientInputBoundary;
import use_case.search_patient.SearchPatientInputData;

/**
 * Controller for the SearchPatient Use Case.
 */

public class SearchPatientController {

    private final SearchPatientInputBoundary searchPatientInteractor;

    public SearchPatientController(SearchPatientInputBoundary searchPatientInteractor) {
        this.searchPatientInteractor = searchPatientInteractor;
    }

    /**
     * Executes the SearchPatient Use Case.
     * @param doctorUsername the username of the doctor
     * @param searchQuery the search text typed by the doctor
     */
    public void execute(String doctorUsername, String searchQuery) {
        final SearchPatientInputData searchPatientInputData = new SearchPatientInputData(doctorUsername, searchQuery);
        searchPatientInteractor.execute(searchPatientInputData);
    }
}
