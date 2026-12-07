package facultyportal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * One class that someone on leave has asked a colleague to take ({@code load_arrangement}).
 * The colleague accepts or declines it before the head of department sees the leave.
 */
@Entity
@Table(name = "load_arrangement")
@IdClass(CoverSlot.Key.class)
public class CoverSlot {
    @Id
    @Column(name = "EmpLeaveID")
    private int leaveId;

    @Id
    @Column(name = "Date")
    private LocalDate date;

    @Id
    @Column(name = "Time")
    private String time;

    @Column(name = "Semester")
    private Integer semester;

    @Column(name = "DivBatch")
    private String division;

    @Column(name = "RoomNo")
    private Integer room;

    @Column(name = "SubjectName")
    private String subject;

    @Column(name = "AssignedFaculty")
    private Integer assignedTo;

    @Column(name = "Status", nullable = false)
    private String status;

    @Column(name = "ApproveDate")
    private LocalDate decidedOn;

    protected CoverSlot() {
    }

    public CoverSlot(int leaveId, LocalDate date, String time, int semester, String division, Integer room,
            String subject, int assignedTo) {
        this.leaveId = leaveId;
        this.date = date;
        this.time = time;
        this.semester = semester;
        this.division = division;
        this.room = room;
        this.subject = subject;
        this.assignedTo = assignedTo;
        this.status = LeaveStatus.PENDING;
    }

    public int getLeaveId() { return leaveId; }
    public LocalDate getDate() { return date; }
    public String getTime() { return time; }
    public Integer getSemester() { return semester; }
    public String getSemesterLabel() { return semester == null ? "" : Semesters.label(semester); }
    public String getDivision() { return division; }
    public Integer getRoom() { return room; }
    public String getSubject() { return subject; }
    public Integer getAssignedTo() { return assignedTo; }
    public String getStatus() { return status; }
    public LocalDate getDecidedOn() { return decidedOn; }

    public boolean isPending() {
        return LeaveStatus.PENDING.equalsIgnoreCase(status);
    }

    public boolean isRejected() {
        return LeaveStatus.REJECTED.equalsIgnoreCase(status);
    }

    public void decide(String newStatus, LocalDate on) {
        this.status = newStatus;
        this.decidedOn = on;
    }

    public void reassign(int facultyId) {
        this.assignedTo = facultyId;
        this.status = LeaveStatus.PENDING;
        this.decidedOn = null;
    }

    /** Form key used by the pages: "leaveId|date|time". */
    public String getKey() {
        return leaveId + "|" + date + "|" + time;
    }

    public static class Key implements Serializable {
        private int leaveId;
        private LocalDate date;
        private String time;

        public Key() {
        }

        public Key(int leaveId, LocalDate date, String time) {
            this.leaveId = leaveId;
            this.date = date;
            this.time = time;
        }

        public static Key parse(String value) {
            if (value == null) {
                throw new IllegalArgumentException("Missing class");
            }
            String[] parts = value.split("\\|", -1);
            if (parts.length != 3) {
                throw new IllegalArgumentException("Bad class key");
            }
            return new Key(Integer.parseInt(parts[0]), LocalDate.parse(parts[1]), parts[2]);
        }

        public int leaveId() { return leaveId; }

        @Override
        public boolean equals(Object o) {
            return o instanceof Key k && leaveId == k.leaveId && Objects.equals(date, k.date)
                    && Objects.equals(time, k.time);
        }

        @Override
        public int hashCode() {
            return Objects.hash(leaveId, date, time);
        }
    }
}
