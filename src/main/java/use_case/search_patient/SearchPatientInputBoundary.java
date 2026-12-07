package use_case.search_patient;

public interface SearchPatientInputBoundary {

    /**
     * Executes the SearchPatient use case.
     * @param searchPatientInputData the input data
     */
    void execute(SearchPatientInputData searchPatientInputData);
}
