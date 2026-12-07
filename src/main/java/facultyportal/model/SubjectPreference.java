package facultyportal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "subject_preferences")
@IdClass(SubjectPreference.Key.class)
public class SubjectPreference {
    @Id
    @Column(name = "UserID")
    private int userId;

    @Id
    @Column(name = "SubID")
    private int subjectId;

    protected SubjectPreference() {
    }

    public SubjectPreference(int userId, int subjectId) {
        this.userId = userId;
        this.subjectId = subjectId;
    }

    public int getUserId() { return userId; }
    public int getSubjectId() { return subjectId; }

    public static class Key implements Serializable {
        private int userId;
        private int subjectId;

        @Override
        public boolean equals(Object o) {
            return o instanceof Key k && userId == k.userId && subjectId == k.subjectId;
        }

        @Override
        public int hashCode() {
            return Objects.hash(userId, subjectId);
        }
    }
}
