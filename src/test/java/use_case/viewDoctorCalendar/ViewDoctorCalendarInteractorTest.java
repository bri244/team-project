package use_case.viewDoctorCalendar;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.doctor_calendar.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ViewDoctorCalendarInteractorTest {

    private static final YearMonth MONTH = YearMonth.of(2026, 12);
    private static final LocalDate DAY1 = LocalDate.of(2026, 12, 10);
    private static final LocalDate DAY2 = LocalDate.of(2026, 12, 15);

    private FakeCalendarDAO calendarDAO;
    private RecordingPresenter presenter;
    private ViewDoctorCalendarInteractor interactor;

    @BeforeEach
    void setUp() {
        calendarDAO = new FakeCalendarDAO();
        presenter = new RecordingPresenter();
        interactor = new ViewDoctorCalendarInteractor(calendarDAO, presenter);
    }

    private static ViewDoctorCalendarInputData input(String doctor, YearMonth month) {
        return new ViewDoctorCalendarInputData(doctor, month);
    }

    private static HashMap<LocalDate, List<String[]>> sampleMap() {
        HashMap<LocalDate, List<String[]>> map = new HashMap<>();
        List<String[]> day1 = new ArrayList<>();
        day1.add(new String[]{"09:00-09:30", "<html>Patient: Jane Doe</html>"});
        day1.add(new String[]{"10:00-10:30", "<html>Patient: John Smith</html>"});
        map.put(DAY1, day1);

        List<String[]> day2 = new ArrayList<>();
        day2.add(new String[]{"14:00-14:30", "<html>Patient: Alex Lee</html>"});
        map.put(DAY2, day2);
        return map;
    }


    private static class FakeCalendarDAO implements ViewDoctorCalendarDataAccessInterface {
        final Set<String> doctorsWithAppointments = new HashSet<>();
        final HashMap<String, HashMap<YearMonth, HashMap<LocalDate, List<String[]>>>> data = new HashMap<>();

        int getMapCalls = 0;
        String lastDoctor;
        YearMonth lastMonth;

        void addAppointments(String doctor, YearMonth month, HashMap<LocalDate, List<String[]>> map) {
            doctorsWithAppointments.add(doctor);
            data.computeIfAbsent(doctor, k -> new HashMap<>()).put(month, map);
        }

        @Override
        public HashMap<LocalDate, List<String[]>> getAppointmentMap(String doctorUsername, YearMonth selectedMonth) {
            getMapCalls++;
            lastDoctor = doctorUsername;
            lastMonth = selectedMonth;
            HashMap<YearMonth, HashMap<LocalDate, List<String[]>>> byMonth = data.get(doctorUsername);
            if (byMonth == null || !byMonth.containsKey(selectedMonth)) {
                return new HashMap<>();
            }
            return byMonth.get(selectedMonth);
        }

        @Override
        public Boolean existsAppointment(String doctorUsername) {
            return doctorsWithAppointments.contains(doctorUsername);
        }
    }

    private static class RecordingPresenter implements ViewDoctorCalendarOutputBoundary {
        ViewDoctorCalendarOutputData successData;
        String errorMessage;

        @Override
        public void prepareSuccessView(ViewDoctorCalendarOutputData data) {
            successData = data;
        }

        @Override
        public void prepareFailView(String message) {
            errorMessage = message;
        }
    }


    @Test
    void successTest() {
        HashMap<LocalDate, List<String[]>> map = sampleMap();
        calendarDAO.addAppointments("dr1", MONTH, map);

        interactor.execute(input("dr1", MONTH));

        assertNull(presenter.errorMessage, "Use case failure is unexpected.");
        assertNotNull(presenter.successData);
        assertEquals(MONTH, presenter.successData.getSelectedMonth());

        HashMap<LocalDate, List<String[]>> result = presenter.successData.getDoctorAppointment();
        assertSame(map, result);
        assertEquals(2, result.size());
        assertEquals(2, result.get(DAY1).size());
        assertEquals(1, result.get(DAY2).size());
        // String[] needs assertArrayEquals; assertEquals would compare references.
        assertArrayEquals(new String[]{"09:00-09:30", "<html>Patient: Jane Doe</html>"},
                result.get(DAY1).get(0));
        assertArrayEquals(new String[]{"14:00-14:30", "<html>Patient: Alex Lee</html>"},
                result.get(DAY2).get(0));
    }

    @Test
    void noAppointmentsTest() {
        interactor.execute(input("dr1", MONTH));

        assertNull(presenter.successData, "Use case success is unexpected.");
        assertEquals("No appointment yet", presenter.errorMessage);
        assertEquals(0, calendarDAO.getMapCalls, "Should not load the map when there are no appointments.");
    }

    @Test
    void forwardsInputToDAOTest() {
        calendarDAO.addAppointments("dr1", MONTH, sampleMap());

        interactor.execute(input("dr1", MONTH));

        assertEquals(1, calendarDAO.getMapCalls);
        assertEquals("dr1", calendarDAO.lastDoctor);
        assertEquals(MONTH, calendarDAO.lastMonth);
    }

    @Test
    void differentMonthTest() {
        YearMonth january = YearMonth.of(2027, 1);
        LocalDate janDay = LocalDate.of(2027, 1, 5);
        HashMap<LocalDate, List<String[]>> janMap = new HashMap<>();
        janMap.put(janDay, new ArrayList<>(List.<String[]>of(new String[]{"11:00-11:30", "Jan visit"})));

        calendarDAO.addAppointments("dr1", MONTH, sampleMap());
        calendarDAO.addAppointments("dr1", january, janMap);

        interactor.execute(input("dr1", january));

        assertNull(presenter.errorMessage);
        assertEquals(january, presenter.successData.getSelectedMonth());
        assertEquals(january, calendarDAO.lastMonth);
        assertSame(janMap, presenter.successData.getDoctorAppointment());
        assertTrue(presenter.successData.getDoctorAppointment().containsKey(janDay));
        assertFalse(presenter.successData.getDoctorAppointment().containsKey(DAY1));
    }

    @Test
    void emptyMonthTest() {
        calendarDAO.addAppointments("dr1", MONTH, sampleMap());

        interactor.execute(input("dr1", YearMonth.of(2027, 6)));

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.successData);
        assertTrue(presenter.successData.getDoctorAppointment().isEmpty());
        assertEquals(YearMonth.of(2027, 6), presenter.successData.getSelectedMonth());
    }

    @Test
    void doctorIsolationTest() {
        calendarDAO.addAppointments("dr1", MONTH, sampleMap());

        interactor.execute(input("dr2", MONTH));

        assertNull(presenter.successData);
        assertEquals("No appointment yet", presenter.errorMessage);

        presenter.errorMessage = null;
        interactor.execute(input("dr1", MONTH));

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.successData);
        assertEquals(2, presenter.successData.getDoctorAppointment().size());
    }
}