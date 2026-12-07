package facultyportal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Objects;

/** Which semester teaches a subject, and whether it is offered this term. */
@Entity
@Table(name = "semester_wise_subjects")
@IdClass(SemesterSubject.Key.class)
public class SemesterSubject {
    @Id
    @Column(name = "Semester")
    private String semester;

    @Id
    @Column(name = "SubID")
    private int subjectId;

    @Column(name = "Offered")
    private Integer offered;

    @Column(name = "SemNo")
    private Integer semNo;

    public int getSubjectId() { return subjectId; }
    public int getSemNo() { return semNo == null ? 0 : semNo; }

    public boolean isOffered() {
        return offered != null && offered == 1;
    }

    public void setOffered(boolean value) {
        this.offered = value ? 1 : 0;
    }

    public static class Key implements Serializable {
        private String semester;
        private int subjectId;

        @Override
        public boolean equals(Object o) {
            return o instanceof Key k && subjectId == k.subjectId && Objects.equals(semester, k.semester);
        }

        @Override
        public int hashCode() {
            return Objects.hash(semester, subjectId);
        }
    }
}
