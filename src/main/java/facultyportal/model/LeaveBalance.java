package facultyportal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Days of each leave type a person has taken this year ({@code emp_leave_info}). */
@Entity
@Table(name = "emp_leave_info")
public class LeaveBalance {
    @Id
    @Column(name = "UserID")
    private int userId;

    @Column(name = "SLTaken", nullable = false)
    private float sick;

    @Column(name = "CLTaken", nullable = false)
    private float casual;

    @Column(name = "DLTaken", nullable = false)
    private float duty;

    @Column(name = "PLTaken", nullable = false)
    private float privilege;

    @Column(name = "MLTaken")
    private Float maternity;

    protected LeaveBalance() {
    }

    public LeaveBalance(int userId) {
        this.userId = userId;
        this.maternity = 0f;
    }

    public int getUserId() { return userId; }

    public float taken(int typeId) {
        return switch (typeId) {
            case 1 -> casual;
            case 2 -> sick;
            case 3 -> duty;
            case 4 -> privilege;
            case 5 -> maternity == null ? 0 : Math.max(0, maternity);
            default -> throw new IllegalArgumentException("Unknown leave type " + typeId);
        };
    }

    public void add(int typeId, float days) {
        switch (typeId) {
            case 1 -> casual = Math.max(0, casual + days);
            case 2 -> sick = Math.max(0, sick + days);
            case 3 -> duty = Math.max(0, duty + days);
            case 4 -> privilege = Math.max(0, privilege + days);
            case 5 -> maternity = Math.max(0, taken(5) + days);
            default -> throw new IllegalArgumentException("Unknown leave type " + typeId);
        }
    }
}
