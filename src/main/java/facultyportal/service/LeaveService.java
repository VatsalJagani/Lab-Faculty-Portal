package facultyportal.service;

import facultyportal.db.Database;
import facultyportal.model.CoverSlot;
import facultyportal.model.Employee;
import facultyportal.model.LeaveBalance;
import facultyportal.model.LeaveKind;
import facultyportal.model.LeaveRequest;
import facultyportal.model.LeaveStatus;
import facultyportal.model.LeaveType;
import facultyportal.model.Semesters;
import facultyportal.security.CurrentUser;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.hibernate.Session;

/** Applying for leave, arranging class cover, and the head of department's decisions. */
public final class LeaveService {
    public static final int MAX_DAYS = 180;
    public static final int MAX_SLOTS = 40;

    private final Database db;
    private final Clock clock;

    public LeaveService(Database db, Clock clock) {
        this.db = db;
        this.clock = clock;
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    // ---------------------------------------------------------------- what people can apply for

    public record Balance(String label, Integer allowed, float taken, Float left) {
    }

    public List<LeaveKind> kindsFor(CurrentUser user) {
        List<LeaveKind> kinds = new ArrayList<>(List.of(LeaveKind.CASUAL, LeaveKind.HALF_CASUAL, LeaveKind.SICK,
                LeaveKind.DUTY));
        if (!user.isTeaching()) {
            kinds.add(LeaveKind.PRIVILEGE);
        }
        if (user.isFemale()) {
            kinds.add(LeaveKind.MATERNITY);
        }
        return kinds;
    }

    public List<Balance> balances(CurrentUser user) {
        return db.inTransaction(s -> {
            LeaveBalance balance = s.find(LeaveBalance.class, user.userId());
            List<Balance> out = new ArrayList<>();
            for (LeaveKind kind : kindsFor(user)) {
                if (kind == LeaveKind.HALF_CASUAL) {
                    continue;
                }
                LeaveType type = s.find(LeaveType.class, kind.typeId());
                Integer allowed = type == null ? null : type.getAllowed();
                float taken = balance == null ? 0 : balance.taken(kind.typeId());
                Float left = allowed == null ? null : Math.max(0, allowed - taken);
                out.add(new Balance(kind.label(), allowed, taken, left));
            }
            return out;
        });
    }

    public record Colleague(int id, String name, String initials) {
    }

    /** People in the same department who can take a class, not counting the person asking. */
    public List<Colleague> colleagues(CurrentUser user) {
        return db.inTransaction(s -> colleagues(s, user.departmentId()).stream()
                .filter(c -> c.id() != user.userId()).toList());
    }

    private static List<Colleague> colleagues(Session s, int departmentId) {
        List<Object[]> rows = s.createSelectionQuery(
                "select e, a.initials, a.userType from Employee e join Account a on a.userId = e.id "
                        + "where e.departmentId = :dep order by e.firstName, e.lastName", Object[].class)
                .setParameter("dep", departmentId).getResultList();
        List<Colleague> out = new ArrayList<>();
        for (Object[] row : rows) {
            Employee e = (Employee) row[0];
            if (facultyportal.model.Role.fromDb((String) row[2]).teaches()) {
                out.add(new Colleague(e.getId(), e.getDisplayName(), (String) row[1]));
            }
        }
        return out;
    }

    public List<String> subjectNames() {
        return db.inTransaction(s -> s.createSelectionQuery(
                "select distinct trim(sub.shortName) from Subject sub order by 1", String.class).getResultList());
    }

    // ---------------------------------------------------------------- applying

    public record SlotForm(String date, String time, String semester, String division, String room, String subject,
            String faculty) {
        boolean blank() {
            return isBlank(date) && isBlank(time) && isBlank(division) && isBlank(room) && isBlank(subject)
                    && isBlank(faculty);
        }

        private static boolean isBlank(String s) {
            return s == null || s.isBlank();
        }
    }

    public record Application(String kind, String start, String end, String reason, String address, String remark,
            List<SlotForm> slots) {
    }

    /** Saves the request and its class cover in one go. Returns the new request's id. */
    public int apply(CurrentUser user, Application form) {
        LeaveKind kind;
        try {
            kind = LeaveKind.valueOf(String.valueOf(form.kind()));
        } catch (IllegalArgumentException e) {
            throw new UserError("Pick a leave type.");
        }
        if (!kindsFor(user).contains(kind)) {
            throw new UserError("You can't apply for " + kind.label().toLowerCase(java.util.Locale.ROOT) + ".");
        }
        LocalDate start = Text.date(form.start(), "the first day of leave");
        LocalDate end = kind == LeaveKind.HALF_CASUAL ? start : Text.date(form.end(), "the last day of leave");
        if (start.isBefore(today())) {
            throw new UserError("Leave can't start in the past.");
        }
        if (end.isBefore(start)) {
            throw new UserError("The last day can't be before the first day.");
        }
        if (java.time.temporal.ChronoUnit.DAYS.between(start, end) >= MAX_DAYS) {
            throw new UserError("One request can cover at most " + MAX_DAYS + " days.");
        }
        String reason = Text.required(form.reason(), "the reason", 200);
        String address = Text.required(form.address(), "where you can be reached", 200);
        String remark = Text.optional(form.remark(), "the note", 200);
        BigDecimal days = kind.days(start, end);

        List<SlotForm> slotForms = form.slots() == null ? List.of()
                : form.slots().stream().filter(f -> !f.blank()).toList();
        if (slotForms.size() > MAX_SLOTS) {
            throw new UserError("Add at most " + MAX_SLOTS + " classes.");
        }

        return db.inTransaction(s -> {
            Set<Integer> allowedFaculty = colleagues(s, user.departmentId()).stream().map(Colleague::id)
                    .filter(id -> id != user.userId()).collect(Collectors.toSet());
            List<CoverSlot> slots = new ArrayList<>();
            Set<String> seen = new HashSet<>();
            int row = 0;
            for (SlotForm f : slotForms) {
                row++;
                LocalDate date = Text.date(f.date(), "the date of class " + row);
                if (date.isBefore(start) || date.isAfter(end)) {
                    throw new UserError("Class " + row + " has to fall within your leave.");
                }
                String time = time(f.time(), row);
                if (!seen.add(date + " " + time)) {
                    throw new UserError("Class " + row + " has the same date and time as another class.");
                }
                int sem = Text.number(f.semester(), "the semester of class " + row);
                if (!Semesters.valid(sem)) {
                    throw new UserError("Pick the semester of class " + row + ".");
                }
                String division = Text.optional(f.division(), "the division of class " + row, 5);
                Integer room = null;
                if (f.room() != null && !f.room().isBlank()) {
                    room = Text.number(f.room(), "the room of class " + row);
                    if (room < 0 || room > 99_999) {
                        throw new UserError("Check the room of class " + row + ".");
                    }
                }
                String subject = Text.required(f.subject(), "the subject of class " + row, 50);
                int faculty = Text.number(f.faculty(), "who takes class " + row);
                if (!allowedFaculty.contains(faculty)) {
                    throw new UserError("Pick a colleague from your department for class " + row + ".");
                }
                slots.add(new CoverSlot(0, date, time, sem, division, room, subject, faculty));
            }

            LeaveBalance balance = locked(s, LeaveBalance.class, "emp_leave_info", "UserID", user.userId());
            if (balance == null) {
                balance = new LeaveBalance(user.userId());
                s.persist(balance);
            }
            LeaveType type = s.find(LeaveType.class, kind.typeId());
            if (type != null && type.getAllowed() != null) {
                BigDecimal left = BigDecimal.valueOf(type.getAllowed())
                        .subtract(BigDecimal.valueOf(balance.taken(kind.typeId())));
                if (days.compareTo(left) > 0) {
                    throw new UserError("You have " + left.max(BigDecimal.ZERO).stripTrailingZeros().toPlainString()
                            + " days of " + LeaveKind.nameOf(kind.typeId()).toLowerCase(java.util.Locale.ROOT)
                            + " left, and this request needs " + days.stripTrailingZeros().toPlainString() + ".");
                }
            }
            balance.add(kind.typeId(), days.floatValue());
            LeaveRequest request = new LeaveRequest(user.userId(), kind.typeId(), today(), start, end, days.floatValue(),
                    reason, address, remark);
            s.persist(request);
            s.flush();
            for (CoverSlot slot : slots) {
                s.persist(new CoverSlot(request.getId(), slot.getDate(), slot.getTime(), slot.getSemester(),
                        slot.getDivision(), slot.getRoom(), slot.getSubject(), slot.getAssignedTo()));
            }
            return request.getId();
        });
    }

    private static String time(String value, int row) {
        try {
            return LocalTime.parse(value == null ? "" : value.strip()).withSecond(0).withNano(0).toString();
        } catch (DateTimeParseException e) {
            throw new UserError("Pick the time of class " + row + ".");
        }
    }

    // ---------------------------------------------------------------- my leave

    public record SlotView(CoverSlot slot, String colleague) {
    }

    public record RequestView(LeaveRequest request, String person, List<SlotView> slots) {
        public boolean isReady() {
            return request.isPending() && slots.stream().allMatch(v -> LeaveStatus.APPROVED.equalsIgnoreCase(v.slot().getStatus()));
        }

        public long getWaitingCount() {
            return slots.stream().filter(v -> v.slot().isPending()).count();
        }

        public long getDeclinedCount() {
            return slots.stream().filter(v -> v.slot().isRejected()).count();
        }

        public boolean getReady() {
            return isReady();
        }
    }

    public List<RequestView> myRequests(CurrentUser user) {
        return db.inTransaction(s -> views(s, s.createSelectionQuery(
                "from LeaveRequest where userId = :u order by startDate desc, id desc", LeaveRequest.class)
                .setParameter("u", user.userId()).getResultList()));
    }

    private static List<RequestView> views(Session s, List<LeaveRequest> requests) {
        if (requests.isEmpty()) {
            return List.of();
        }
        List<Integer> ids = requests.stream().map(LeaveRequest::getId).toList();
        List<CoverSlot> slots = s.createSelectionQuery(
                "from CoverSlot where leaveId in :ids order by date, time", CoverSlot.class)
                .setParameter("ids", ids).getResultList();
        Set<Integer> people = new HashSet<>();
        requests.forEach(r -> people.add(r.getUserId()));
        slots.forEach(c -> {
            if (c.getAssignedTo() != null) {
                people.add(c.getAssignedTo());
            }
        });
        Map<Integer, String> names = s.createSelectionQuery("from Employee where id in :ids", Employee.class)
                .setParameter("ids", people).getResultList().stream()
                .collect(Collectors.toMap(Employee::getId, Employee::getDisplayName));
        Map<Integer, List<SlotView>> byLeave = new LinkedHashMap<>();
        for (CoverSlot c : slots) {
            byLeave.computeIfAbsent(c.getLeaveId(), k -> new ArrayList<>())
                    .add(new SlotView(c, names.getOrDefault(c.getAssignedTo(), "Someone who has left")));
        }
        return requests.stream().map(r -> new RequestView(r, names.getOrDefault(r.getUserId(), ""),
                byLeave.getOrDefault(r.getId(), List.of()))).toList();
    }

    public void cancel(CurrentUser user, int leaveId) {
        db.run(s -> {
            LeaveRequest request = locked(s, LeaveRequest.class, "emp_leave_request", "EmpLeaveID", leaveId);
            if (request == null || request.getUserId() != user.userId()) {
                throw new UserError("That request isn't yours.");
            }
            if (!request.isPending()) {
                throw new UserError("Only a pending request can be cancelled.");
            }
            refund(s, request);
            request.decide(LeaveStatus.CANCELLED, request.getHodRemark(), today());
            for (CoverSlot slot : slotsOf(s, leaveId)) {
                slot.decide(LeaveStatus.CANCELLED, today());
            }
        });
    }

    public void reassign(CurrentUser user, String slotKey, String facultyValue) {
        CoverSlot.Key key = key(slotKey);
        int faculty = Text.number(facultyValue, "a colleague");
        db.run(s -> {
            LeaveRequest request = locked(s, LeaveRequest.class, "emp_leave_request", "EmpLeaveID", key.leaveId());
            if (request == null || request.getUserId() != user.userId()) {
                throw new UserError("That class isn't part of your leave.");
            }
            if (!request.isPending()) {
                throw new UserError("This request has already been decided.");
            }
            CoverSlot slot = s.find(CoverSlot.class, key);
            if (slot == null || !slot.isRejected()) {
                throw new UserError("Only a declined class can go to someone else.");
            }
            boolean colleague = colleagues(s, user.departmentId()).stream()
                    .anyMatch(c -> c.id() == faculty && c.id() != user.userId());
            if (!colleague) {
                throw new UserError("Pick a colleague from your department.");
            }
            slot.reassign(faculty);
        });
    }

    // ---------------------------------------------------------------- previous terms

    public record PastRequest(String term, String type, LocalDate start, LocalDate end, float days, String reason,
            String status) {
    }

    public List<String> pastTerms(CurrentUser user) {
        return db.inTransaction(s -> s.createNativeQuery(
                "select distinct Year from backup_emp_leave_request where UserID = :u order by Year desc", String.class)
                .setParameter("u", user.userId()).getResultList());
    }

    public List<PastRequest> pastRequests(CurrentUser user, String term) {
        return db.inTransaction(s -> {
            List<Object[]> rows = s.createNativeQuery(
                    "select Year, LeaveType, StartDate, EndDate, NoOfDays, Reason, Status from backup_emp_leave_request "
                            + "where UserID = :u and Year = :y order by StartDate desc", Object[].class)
                    .setParameter("u", user.userId()).setParameter("y", term).getResultList();
            return rows.stream().map(r -> new PastRequest((String) r[0], LeaveKind.nameOf(((Number) r[1]).intValue()),
                    toDate(r[2]), toDate(r[3]), ((Number) r[4]).floatValue(), (String) r[5], (String) r[6])).toList();
        });
    }

    private static LocalDate toDate(Object o) {
        if (o instanceof LocalDate d) {
            return d;
        }
        if (o instanceof java.sql.Date d) {
            return d.toLocalDate();
        }
        return o == null ? null : LocalDate.parse(o.toString());
    }

    // ---------------------------------------------------------------- covering for colleagues

    public record CoverRequest(CoverSlot slot, String from, String reason, String leaveStatus) {
        public boolean isOpen() {
            return slot.isPending() && LeaveStatus.PENDING.equalsIgnoreCase(leaveStatus);
        }

        public boolean getOpen() {
            return isOpen();
        }
    }

    public List<CoverRequest> coverRequests(CurrentUser user) {
        return db.inTransaction(s -> {
            List<CoverSlot> slots = s.createSelectionQuery(
                    "from CoverSlot where assignedTo = :u order by date desc, time", CoverSlot.class)
                    .setParameter("u", user.userId()).getResultList();
            if (slots.isEmpty()) {
                return List.of();
            }
            Map<Integer, LeaveRequest> requests = s.createSelectionQuery("from LeaveRequest where id in :ids",
                    LeaveRequest.class).setParameter("ids", slots.stream().map(CoverSlot::getLeaveId).toList())
                    .getResultList().stream().collect(Collectors.toMap(LeaveRequest::getId, Function.identity()));
            Map<Integer, String> names = s.createSelectionQuery("from Employee where id in :ids", Employee.class)
                    .setParameter("ids", requests.values().stream().map(LeaveRequest::getUserId).toList())
                    .getResultList().stream().collect(Collectors.toMap(Employee::getId, Employee::getDisplayName));
            List<CoverRequest> out = new ArrayList<>();
            for (CoverSlot slot : slots) {
                LeaveRequest r = requests.get(slot.getLeaveId());
                if (r != null) {
                    out.add(new CoverRequest(slot, names.getOrDefault(r.getUserId(), ""), r.getReason(), r.getStatus()));
                }
            }
            out.sort((a, b) -> Boolean.compare(b.isOpen(), a.isOpen()));
            return out;
        });
    }

    public void answerCover(CurrentUser user, String slotKey, boolean accept) {
        CoverSlot.Key key = key(slotKey);
        db.run(s -> {
            LeaveRequest request = locked(s, LeaveRequest.class, "emp_leave_request", "EmpLeaveID", key.leaveId());
            CoverSlot slot = s.find(CoverSlot.class, key);
            if (slot == null || request == null || slot.getAssignedTo() == null || slot.getAssignedTo() != user.userId()) {
                throw new UserError("That class wasn't asked of you.");
            }
            if (!slot.isPending() || !request.isPending()) {
                throw new UserError("You've already answered that one.");
            }
            slot.decide(accept ? LeaveStatus.APPROVED : LeaveStatus.REJECTED, today());
        });
    }

    // ---------------------------------------------------------------- head of department

    public record Queue(List<RequestView> ready, List<RequestView> waiting) {
    }

    public Queue hodQueue(CurrentUser hod) {
        return db.inTransaction(s -> {
            List<RequestView> all = views(s, s.createSelectionQuery(
                    "select r from LeaveRequest r join Employee e on e.id = r.userId "
                            + "where e.departmentId = :dep and r.status = :pending order by r.startDate, r.id",
                    LeaveRequest.class).setParameter("dep", hod.departmentId())
                    .setParameter("pending", LeaveStatus.PENDING).getResultList());
            return new Queue(all.stream().filter(RequestView::isReady).toList(),
                    all.stream().filter(v -> !v.isReady()).toList());
        });
    }

    public void decide(CurrentUser hod, int leaveId, boolean approve, String remarkValue) {
        String remark = Text.optional(remarkValue, "the remark", 200);
        db.run(s -> {
            LeaveRequest request = locked(s, LeaveRequest.class, "emp_leave_request", "EmpLeaveID", leaveId);
            Employee applicant = request == null ? null : s.find(Employee.class, request.getUserId());
            if (applicant == null || applicant.getDepartmentId() != hod.departmentId()) {
                throw new UserError("That request isn't from your department.");
            }
            if (!request.isPending()) {
                throw new UserError("That request has already been decided.");
            }
            boolean covered = slotsOf(s, leaveId).stream()
                    .allMatch(c -> LeaveStatus.APPROVED.equalsIgnoreCase(c.getStatus()));
            if (approve && !covered) {
                throw new UserError("Every class has to be covered before the leave can be approved.");
            }
            if (!approve) {
                refund(s, request);
            }
            request.decide(approve ? LeaveStatus.APPROVED : LeaveStatus.REJECTED, remark, today());
        });
    }

    public record History(String person, List<RequestView> requests) {
    }

    public History history(CurrentUser hod, String userName) {
        return db.inTransaction(s -> {
            facultyportal.model.Account account = userName == null ? null
                    : s.find(facultyportal.model.Account.class, userName.strip());
            Employee e = account == null ? null : s.find(Employee.class, account.getUserId());
            if (e == null || e.getDepartmentId() != hod.departmentId()) {
                throw new UserError("Pick someone from your department.");
            }
            return new History(e.getDisplayName(), views(s, s.createSelectionQuery(
                    "from LeaveRequest where userId = :u order by startDate desc, id desc", LeaveRequest.class)
                    .setParameter("u", e.getId()).getResultList()));
        });
    }

    /** "2027-odd" from August to December, "2027-even" from January to July, as before. */
    public String termLabel() {
        LocalDate now = today();
        return now.getYear() + "-" + (now.getMonthValue() >= 8 ? "odd" : "even");
    }

    public long pendingInDepartment(CurrentUser hod) {
        return db.inTransaction(s -> s.createSelectionQuery(
                "select count(r) from LeaveRequest r join Employee e on e.id = r.userId "
                        + "where e.departmentId = :dep and r.status = :pending", Long.class)
                .setParameter("dep", hod.departmentId()).setParameter("pending", LeaveStatus.PENDING)
                .getSingleResult());
    }

    /**
     * Moves this department's leave records into the backup tables under the term label and
     * starts everyone's balance from zero. Other departments are left alone.
     */
    public String closeYear(CurrentUser hod) {
        String label = termLabel();
        db.run(s -> {
            int dep = hod.departmentId();
            String inDep = " join employees e on e.ID = %s where e.DepID = :dep";
            s.createNativeMutationQuery("replace into backup_emp_leave_info "
                    + "(Year, UserID, SLTaken, CLTaken, DLTaken, PLTaken, MLTaken) "
                    + "select :y, i.UserID, i.SLTaken, i.CLTaken, i.DLTaken, i.PLTaken, i.MLTaken from emp_leave_info i"
                    + inDep.formatted("i.UserID")).setParameter("y", label).setParameter("dep", dep).executeUpdate();
            s.createNativeMutationQuery("replace into backup_load_arrangement "
                    + "(Year, EmpLeaveID, Date, Time, Semester, DivBatch, RoomNo, SubjectName, AssignedFaculty, Status, ApproveDate) "
                    + "select :y, l.EmpLeaveID, l.Date, l.Time, l.Semester, l.DivBatch, l.RoomNo, l.SubjectName, "
                    + "l.AssignedFaculty, l.Status, l.ApproveDate from load_arrangement l "
                    + "join emp_leave_request r on r.EmpLeaveID = l.EmpLeaveID" + inDep.formatted("r.UserID"))
                    .setParameter("y", label).setParameter("dep", dep).executeUpdate();
            s.createNativeMutationQuery("replace into backup_emp_leave_request "
                    + "(Year, EmpLeaveID, UserID, LeaveType, ApplyDate, StartDate, EndDate, ApproveDate, NoOfDays, "
                    + "Reason, AddressDuringLeave, Remark, HodRemark, Status) "
                    + "select :y, r.EmpLeaveID, r.UserID, r.LeaveType, r.ApplyDate, r.StartDate, r.EndDate, r.ApproveDate, "
                    + "r.NoOfDays, r.Reason, r.AddressDuringLeave, r.Remark, r.HodRemark, r.Status from emp_leave_request r"
                    + inDep.formatted("r.UserID")).setParameter("y", label).setParameter("dep", dep).executeUpdate();
            s.createNativeMutationQuery("delete l from load_arrangement l join emp_leave_request r "
                    + "on r.EmpLeaveID = l.EmpLeaveID" + inDep.formatted("r.UserID"))
                    .setParameter("dep", dep).executeUpdate();
            s.createNativeMutationQuery("delete r from emp_leave_request r" + inDep.formatted("r.UserID"))
                    .setParameter("dep", dep).executeUpdate();
            s.createNativeMutationQuery("update emp_leave_info i join employees e on e.ID = i.UserID "
                    + "set i.SLTaken = 0, i.CLTaken = 0, i.DLTaken = 0, i.PLTaken = 0, i.MLTaken = 0 where e.DepID = :dep")
                    .setParameter("dep", dep).executeUpdate();
            s.createNativeMutationQuery("insert ignore into emp_leave_info (UserID, SLTaken, CLTaken, DLTaken, PLTaken, MLTaken) "
                    + "select u.UserID, 0, 0, 0, 0, 0 from users u join employees e on e.ID = u.UserID where e.DepID = :dep")
                    .setParameter("dep", dep).executeUpdate();
        });
        return label;
    }

    // ---------------------------------------------------------------- helpers

    private static List<CoverSlot> slotsOf(Session s, int leaveId) {
        return s.createSelectionQuery("from CoverSlot where leaveId = :id", CoverSlot.class)
                .setParameter("id", leaveId).getResultList();
    }

    private static void refund(Session s, LeaveRequest request) {
        LeaveBalance balance = locked(s, LeaveBalance.class, "emp_leave_info", "UserID", request.getUserId());
        if (balance != null) {
            balance.add(request.getTypeId(), -request.getDays());
        }
    }

    private static CoverSlot.Key key(String value) {
        try {
            return CoverSlot.Key.parse(value);
        } catch (RuntimeException e) {
            throw new UserError("That class wasn't found.");
        }
    }

    /**
     * Loads a row and holds its lock until the transaction ends, so two requests can't both spend the
     * same days. A plain {@code SELECT ... FOR UPDATE} works on both MySQL and MariaDB (XAMPP), which
     * Hibernate's {@code FOR UPDATE OF} does not. Table and column names are constants, never input.
     */
    private static <T> T locked(Session s, Class<T> type, String table, String idColumn, int id) {
        s.createNativeQuery("select " + idColumn + " from " + table + " where " + idColumn + " = :id for update",
                Object.class).setParameter("id", id).getResultList();
        T entity = s.find(type, id);
        if (entity != null) {
            s.refresh(entity);
        }
        return entity;
    }
}
