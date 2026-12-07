package facultyportal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Whether a department is collecting subject preferences, and for which term
 * ({@code subject_preference_settings}). "odd" or "even" is open; anything else is closed.
 */
@Entity
@Table(name = "subject_preference_settings")
public class PreferenceWindow {
    @Id
    @Column(name = "DepID")
    private int departmentId;

    @Column(name = "SemType", nullable = false)
    private String term;

    protected PreferenceWindow() {
    }

    public PreferenceWindow(int departmentId, String term) {
        this.departmentId = departmentId;
        this.term = term;
    }

    public Term getTerm() {
        return Term.parse(term);
    }

    public void setTerm(Term value) {
        // "null" is what the first version stored for a closed window.
        this.term = value == null ? "null" : value.dbValue();
    }
}
