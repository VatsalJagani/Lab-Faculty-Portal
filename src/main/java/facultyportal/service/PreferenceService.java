package facultyportal.service;

import facultyportal.db.Database;
import facultyportal.model.Employee;
import facultyportal.model.PreferenceWindow;
import facultyportal.model.Role;
import facultyportal.model.SemesterSubject;
import facultyportal.model.Semesters;
import facultyportal.model.SlotPreference;
import facultyportal.model.Subject;
import facultyportal.model.SubjectPreference;
import facultyportal.model.Term;
import facultyportal.security.CurrentUser;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.hibernate.Session;

/** Subject and time-slot preferences that teaching staff give before each term. */
public final class PreferenceService {
    public static final int MIN_SUBJECTS = 3;
    public static final List<String> SLOTS = List.of("Morning", "Noon", "Any");

    private final Database db;
    private final LeaveService leave;

    public PreferenceService(Database db, LeaveService leave) {
        this.db = db;
        this.leave = leave;
    }

    /** The term that is open for preferences, or null when the window is closed. */
    public Term openTerm(int departmentId) {
        return db.inTransaction(s -> openTerm(s, departmentId));
    }

    private static Term openTerm(Session s, int departmentId) {
        PreferenceWindow window = s.find(PreferenceWindow.class, departmentId);
        return window == null ? null : window.getTerm();
    }

    public void setWindow(CurrentUser coordinator, String value) {
        Term term = "closed".equals(value) ? null : Term.parse(value);
        if (term == null && !"closed".equals(value)) {
            throw new UserError("Pick odd term, even term or closed.");
        }
        db.run(s -> {
            PreferenceWindow window = s.find(PreferenceWindow.class, coordinator.departmentId());
            if (window == null) {
                window = new PreferenceWindow(coordinator.departmentId(), "null");
                s.persist(window);
            }
            window.setTerm(term);
        });
    }

    public record SubjectRow(int id, String name, String code, String shortName, boolean offered) {
    }

    /** Subjects taught in the term, grouped by semester ("B.Tech. 3"). */
    public Map<String, List<SubjectRow>> catalogue(Term term, boolean offeredOnly) {
        return db.inTransaction(s -> catalogue(s, term, offeredOnly));
    }

    private static Map<String, List<SubjectRow>> catalogue(Session s, Term term, boolean offeredOnly) {
        Map<Integer, Subject> subjects = s.createSelectionQuery("from Subject", Subject.class).getResultList().stream()
                .collect(Collectors.toMap(Subject::getId, Function.identity()));
        Map<Integer, List<SubjectRow>> bySemester = new TreeMap<>();
        for (SemesterSubject link : s.createSelectionQuery("from SemesterSubject order by semNo, subjectId",
                SemesterSubject.class).getResultList()) {
            Subject subject = subjects.get(link.getSubjectId());
            if (subject == null || !term.includes(link.getSemNo()) || (offeredOnly && !link.isOffered())) {
                continue;
            }
            bySemester.computeIfAbsent(link.getSemNo(), k -> new ArrayList<>()).add(new SubjectRow(subject.getId(),
                    subject.getName(), subject.getCode(), subject.getShortName(), link.isOffered()));
        }
        Map<String, List<SubjectRow>> out = new LinkedHashMap<>();
        bySemester.forEach((sem, rows) -> out.put(Semesters.label(sem), rows));
        return out;
    }

    public record Choices(Set<Integer> subjects, String slot) {
    }

    public Choices choices(CurrentUser user) {
        return db.inTransaction(s -> {
            Set<Integer> picked = new HashSet<>(s.createSelectionQuery(
                    "select subjectId from SubjectPreference where userId = :u", Integer.class)
                    .setParameter("u", user.userId()).getResultList());
            SlotPreference slot = s.find(SlotPreference.class, user.userId());
            return new Choices(picked, slot == null ? null : slot.getSlot());
        });
    }

    public void save(CurrentUser user, String[] subjectValues, String slotValue) {
        if (!user.isTeaching()) {
            throw new UserError("Subject preferences are for teaching staff.");
        }
        if (slotValue == null || !SLOTS.contains(slotValue)) {
            throw new UserError("Pick when you'd like to teach.");
        }
        Set<Integer> picked = new HashSet<>();
        for (String v : subjectValues == null ? new String[0] : subjectValues) {
            picked.add(Text.number(v, "subjects from the list"));
        }
        if (picked.size() < MIN_SUBJECTS) {
            throw new UserError("Pick at least " + MIN_SUBJECTS + " subjects.");
        }
        db.run(s -> {
            Term term = openTerm(s, user.departmentId());
            if (term == null) {
                throw new UserError("Preferences are closed right now.");
            }
            Set<Integer> offered = catalogue(s, term, true).values().stream().flatMap(List::stream)
                    .map(SubjectRow::id).collect(Collectors.toSet());
            if (!offered.containsAll(picked)) {
                throw new UserError("Pick subjects from this term's list.");
            }
            s.createMutationQuery("delete from SubjectPreference where userId = :u")
                    .setParameter("u", user.userId()).executeUpdate();
            for (int id : picked) {
                s.persist(new SubjectPreference(user.userId(), id));
            }
            SlotPreference slot = s.find(SlotPreference.class, user.userId());
            if (slot == null) {
                s.persist(new SlotPreference(user.userId(), slotValue));
            } else {
                slot.setSlot(slotValue);
            }
        });
    }

    public void setOffered(CurrentUser coordinator, String termValue, String[] subjectValues) {
        Term term = Term.parse(termValue);
        if (term == null) {
            throw new UserError("Pick odd or even term.");
        }
        Set<Integer> offered = new HashSet<>();
        for (String v : subjectValues == null ? new String[0] : subjectValues) {
            offered.add(Text.number(v, "subjects from the list"));
        }
        db.run(s -> {
            for (SemesterSubject link : s.createSelectionQuery("from SemesterSubject", SemesterSubject.class)
                    .getResultList()) {
                if (term.includes(link.getSemNo())) {
                    link.setOffered(offered.contains(link.getSubjectId()));
                }
            }
        });
    }

    /** One line of the report: what it's about, an optional short form, and who or what is listed. */
    public record ReportRow(String key, String detail, List<String> values) {
    }

    /** Who picked what, for one of three views: "subject", "faculty" or "slot". */
    public List<ReportRow> report(CurrentUser coordinator, Term term, String view) {
        return db.inTransaction(s -> {
            List<Object[]> staff = s.createSelectionQuery(
                    "select e, a.initials, a.userType from Employee e join Account a on a.userId = e.id "
                            + "where e.departmentId = :dep order by a.initials", Object[].class)
                    .setParameter("dep", coordinator.departmentId()).getResultList();
            Map<Integer, String> initials = new LinkedHashMap<>();
            for (Object[] row : staff) {
                if (Role.fromDb((String) row[2]).teaches()) {
                    initials.put(((Employee) row[0]).getId(), (String) row[1]);
                }
            }
            List<SubjectRow> subjects = catalogue(s, term, true).values().stream().flatMap(List::stream).toList();
            Map<Integer, SubjectRow> subjectRows = subjects.stream()
                    .collect(Collectors.toMap(SubjectRow::id, Function.identity(), (a, b) -> a, LinkedHashMap::new));
            Map<Integer, String> subjectNames = subjects.stream()
                    .collect(Collectors.toMap(SubjectRow::id, SubjectRow::shortName, (a, b) -> a, LinkedHashMap::new));
            List<SubjectPreference> prefs = initials.isEmpty() ? List.of() : s.createSelectionQuery(
                    "from SubjectPreference where userId in :ids", SubjectPreference.class)
                    .setParameter("ids", initials.keySet()).getResultList();
            List<ReportRow> out = new ArrayList<>();
            switch (view) {
                case "faculty" -> initials.forEach((id, ini) -> out.add(new ReportRow(ini, null, prefs.stream()
                        .filter(p -> p.getUserId() == id && subjectNames.containsKey(p.getSubjectId()))
                        .map(p -> subjectNames.get(p.getSubjectId())).sorted().toList())));
                case "slot" -> {
                    Map<Integer, String> slots = new LinkedHashMap<>();
                    if (!initials.isEmpty()) {
                        for (Object[] row : s.createSelectionQuery(
                                "select userId, slot from SlotPreference where userId in :ids", Object[].class)
                                .setParameter("ids", initials.keySet()).getResultList()) {
                            slots.put((Integer) row[0], (String) row[1]);
                        }
                    }
                    for (String slot : SLOTS) {
                        out.add(new ReportRow(slot, null, slots.entrySet().stream().filter(e -> slot.equals(e.getValue()))
                                .map(e -> initials.get(e.getKey())).sorted().toList()));
                    }
                }
                default -> subjectRows.forEach((id, row) -> out.add(new ReportRow(row.name(), row.shortName(), prefs.stream()
                        .filter(p -> p.getSubjectId() == id).map(p -> initials.get(p.getUserId())).sorted().toList())));
            }
            return out;
        });
    }

    /** Archives this department's preferences under the term label and clears them. */
    public String closeTerm(CurrentUser coordinator) {
        String label = leave.termLabel();
        db.run(s -> {
            int dep = coordinator.departmentId();
            s.createNativeMutationQuery("replace into backup_slot_preference (Year, UserID, Slot) "
                    + "select :y, p.UserID, p.Slot from slot_preference p join employees e on e.ID = p.UserID where e.DepID = :dep")
                    .setParameter("y", label).setParameter("dep", dep).executeUpdate();
            s.createNativeMutationQuery("replace into backup_subject_preferences (Year, UserID, SubID) "
                    + "select :y, p.UserID, p.SubID from subject_preferences p join employees e on e.ID = p.UserID where e.DepID = :dep")
                    .setParameter("y", label).setParameter("dep", dep).executeUpdate();
            s.createNativeMutationQuery("delete p from slot_preference p join employees e on e.ID = p.UserID where e.DepID = :dep")
                    .setParameter("dep", dep).executeUpdate();
            s.createNativeMutationQuery("delete p from subject_preferences p join employees e on e.ID = p.UserID where e.DepID = :dep")
                    .setParameter("dep", dep).executeUpdate();
        });
        return label;
    }

}
