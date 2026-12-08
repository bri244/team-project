package views;

import entity.Patient;
import interface_adapter.ViewManagerModel;
import interface_adapter.doctor_calendar.CalendarViewModel;
import interface_adapter.search_patient.SearchPatientController;
import interface_adapter.search_patient.SearchPatientState;
import interface_adapter.search_patient.SearchPatientViewModel;
import interface_adapter.search_patient.SearchPatientViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class SearchPatientView extends JPanel implements SearchPatientViewModelListener {

    private final SearchPatientViewModel searchPatientViewModel;
    private final ViewManagerModel viewManagerModel;

    private SearchPatientController searchPatientController;

    private final JTextField searchField = new JTextField(20);
    private final JPanel resultsPanel = new JPanel();

    public SearchPatientView(SearchPatientViewModel searchPatientViewModel, ViewManagerModel viewManagerModel) {
        this.searchPatientViewModel = searchPatientViewModel;
        this.viewManagerModel = viewManagerModel;
        this.searchPatientViewModel.addListener(this);

        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));

        final JLabel title = new JLabel(SearchPatientViewModel.TITLE_LABEL, SwingConstants.CENTER);

        final JButton backButton = new JButton("Back to Calendar");
        backButton.addActionListener(e -> {
            viewManagerModel.setState(CalendarViewModel.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
        });

        final JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> {
            if (searchPatientController != null) {
                final String username = searchPatientViewModel.getState().getUsername();
                searchPatientController.execute(username, searchField.getText());
            }
        });

        final JPanel searchRow = new JPanel(new FlowLayout());
        searchRow.add(new JLabel("Patient name:"));
        searchRow.add(searchField);
        searchRow.add(searchButton);

        final JPanel top = new JPanel(new BorderLayout());
        top.add(backButton, BorderLayout.WEST);
        top.add(title, BorderLayout.CENTER);
        top.add(searchRow, BorderLayout.SOUTH);

        this.setLayout(new BorderLayout());
        this.add(top, BorderLayout.NORTH);
        this.add(new JScrollPane(resultsPanel), BorderLayout.CENTER);
    }

    public void stateChanged() {
        SearchPatientState state = searchPatientViewModel.getState();

        if (state.getUserError() != null) {
            JOptionPane.showMessageDialog(this, state.getUserError());
            state.setUserError(null);
            return;
        }

        drawResults(state);
    }

    private void drawResults(SearchPatientState state) {
        resultsPanel.removeAll();

        final List<Patient> patients = state.getPatients();
        for (Patient patient : patients) {
            final JButton button = new JButton(patient.getPatientName());
            button.addActionListener(e -> showDetail(patient));
            resultsPanel.add(button);
        }

        resultsPanel.revalidate();
        resultsPanel.repaint();
    }

    private void showDetail(Patient patient) {
        JOptionPane.showMessageDialog(this,
                "Name: " + patient.getPatientName() + "\n"
                        + "Email: " + patient.getPatientEmail() + "\n"
                        + "Visit Reason: " + patient.getVisitReason() + "\n"
                        + "Phone: " + patient.getPhoneNumber(),
                SearchPatientViewModel.PATIENT_TITLE_LABEL, JOptionPane.INFORMATION_MESSAGE);
    }

    public void setSearchPatientController(SearchPatientController searchPatientController) {
        this.searchPatientController = searchPatientController;
    }
}