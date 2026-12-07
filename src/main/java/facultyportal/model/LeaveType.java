package facultyportal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Yearly allowance of one leave type. An empty allowance means no limit. */
@Entity
@Table(name = "leave_info")
public class LeaveType {
    @Id
    @Column(name = "LID")
    private int id;

    @Column(name = "LeaveName", nullable = false)
    private String name;

    @Column(name = "LeaveShortName", nullable = false)
    private String shortName;

    @Column(name = "Allowed")
    private Integer allowed;

    public int getId() { return id; }
    public String getName() { return name; }
    public String getShortName() { return shortName; }
    public Integer getAllowed() { return allowed; }
}
