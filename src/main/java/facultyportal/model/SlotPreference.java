package facultyportal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Morning, Noon or Any: when a faculty member would like to teach. */
@Entity
@Table(name = "slot_preference")
public class SlotPreference {
    @Id
    @Column(name = "UserID")
    private int userId;

    @Column(name = "Slot", nullable = false)
    private String slot;

    protected SlotPreference() {
    }

    public SlotPreference(int userId, String slot) {
        this.userId = userId;
        this.slot = slot;
    }

    public String getSlot() { return slot; }
    public void setSlot(String slot) { this.slot = slot; }
}
