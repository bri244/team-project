package use_case.search_patient;

import entity.Appointment;

import java.util.List;

/**
 * DAO interface for the SearchPatient Use Case.
 */
public interface SearchPatientDataAccessInterface {

    /**
     * Returns all appointments of a doctor, so the search can look through their patients.
     * @param doctorUsername the username of a doctor
     * @return the list of all appointments of that doctor
     */
    List<Appointment> getAppointments(String doctorUsername);
}