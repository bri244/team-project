package interface_adapter.search_patient;

import java.util.ArrayList;
import java.util.List;

public class SearchPatientViewModel {
    public static final String TITLE_LABEL = "Search Patient";
    public static final String PATIENT_TITLE_LABEL = "Patient Detail";

    private final List<SearchPatientViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "Search Patient View";

    private SearchPatientState state = new SearchPatientState();

    public SearchPatientState getState() {
        return this.state;
    }

    public void setState(SearchPatientState state) {
        this.state = state;
    }

    public void addListener(SearchPatientViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (SearchPatientViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}