package use_case.search_patient;

/**
 * The output boundary for the SearchPatient Use Case.
 */
public interface SearchPatientOutputBoundary {
    /**
     * Prepares the success view for the SearchPatient Use Case.
     * @param searchPatientOutputData the output data
     */
    void prepareSuccessView(SearchPatientOutputData searchPatientOutputData);

    /**
     * Prepares the failure view for the SearchPatient Use Case.
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}