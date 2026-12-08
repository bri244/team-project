package use_case.search_patient;

import entity.Appointment;
import entity.Patient;

import java.util.ArrayList;
import java.util.List;

public class SearchPatientInteractor implements SearchPatientInputBoundary {
    private final SearchPatientDataAccessInterface searchPatientDataAccessObject;
    private final SearchPatientOutputBoundary searchPatientPresenter;

    public SearchPatientInteractor(SearchPatientDataAccessInterface searchPatientDataAccessObject,
                                   SearchPatientOutputBoundary searchPatientPresenter) {
        this.searchPatientDataAccessObject = searchPatientDataAccessObject;
        this.searchPatientPresenter = searchPatientPresenter;
    }

    @Override
    public void execute(SearchPatientInputData searchPatientInputData) {
        String doctorUsername = searchPatientInputData.getDoctorUsername();
        String searchQuery = searchPatientInputData.getSearchQuery();
        List<Appointment> appointments;
        try {
            appointments = searchPatientDataAccessObject.getAppointments(doctorUsername);
        } catch (RuntimeException e) {
            searchPatientPresenter.prepareFailView("Could not load appointments. Check the Cal.com token.");
            return;
        }
        List<Patient> patients = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment.getPatientName().toLowerCase().contains(searchQuery.toLowerCase())) {
                patients.add(new Patient(appointment.getPatientName(),
                        appointment.getPatientEmail(),
                        appointment.getVisitReason(),
                        appointment.getPhoneNumber()));
            }
        }
        if (patients.isEmpty()) {
            searchPatientPresenter.prepareFailView("No patients found");
        } else {
            SearchPatientOutputData outputData = new SearchPatientOutputData(patients, searchQuery);
            searchPatientPresenter.prepareSuccessView(outputData);
        }
    }
}
