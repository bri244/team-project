package interface_adapter.login;

import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;
import interface_adapter.ViewManagerModel;

import interface_adapter.doctor_calendar.DoctorCalendarState;
import interface_adapter.doctor_calendar.CalendarViewModel;
import interface_adapter.search_patient.SearchPatientState;
import interface_adapter.search_patient.SearchPatientViewModel;

public class LoginPresenter implements LoginOutputBoundary {
    private final LoginViewModel loginViewModel;
    private final CalendarViewModel calendarViewModel;
    private final SearchPatientViewModel searchPatientViewModel;
    private final ViewManagerModel viewManagerModel;

    public LoginPresenter(LoginViewModel loginViewModel,
                          CalendarViewModel calendarViewModel,
                          ViewManagerModel viewManagerModel, SearchPatientViewModel searchPatientViewModel) {
        this.loginViewModel = loginViewModel;
        this.calendarViewModel = calendarViewModel;
        this.searchPatientViewModel = searchPatientViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(LoginOutputData loginOutputData) {
        final DoctorCalendarState calendarState = calendarViewModel.getState();
        calendarState.setUsername(loginOutputData.getUsername());
        this.calendarViewModel.notifyStateChanged();

        final SearchPatientState searchPatientState = searchPatientViewModel.getState();
        searchPatientState.setUsername(loginOutputData.getUsername());
        this.searchPatientViewModel.notifyStateChanged();

        this.loginViewModel.setState(new LoginState());
        this.loginViewModel.notifyStateChanged();

        this.viewManagerModel.setState(CalendarViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final LoginState loginState = loginViewModel.getState();
        loginState.setErrorMessage(errorMessage);
        loginViewModel.notifyStateChanged();
    }

}
