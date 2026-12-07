package interface_adapter.search_patient;

import entity.Patient;
import interface_adapter.ViewManagerModel;
import use_case.search_patient.SearchPatientOutputBoundary;
import use_case.search_patient.SearchPatientOutputData;

import java.util.List;

public class SearchPatientPresenter implements SearchPatientOutputBoundary {

    private final SearchPatientViewModel searchPatientViewModel;
    private final ViewManagerModel viewManagerModel;

    public SearchPatientPresenter(SearchPatientViewModel searchPatientViewModel, ViewManagerModel viewManagerModel) {
        this.searchPatientViewModel = searchPatientViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(SearchPatientOutputData response) {
        final SearchPatientState searchPatientState = searchPatientViewModel.getState();

        List<Patient> patients = response.getPatients();

        searchPatientState.setPatients(patients);
        searchPatientState.setSearchQuery(response.getSearchQuery());

        searchPatientViewModel.notifyStateChanged();

        viewManagerModel.setState(SearchPatientViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final SearchPatientState searchPatientState = searchPatientViewModel.getState();
        searchPatientState.setUserError(errorMessage);
        searchPatientViewModel.notifyStateChanged();
    }
}