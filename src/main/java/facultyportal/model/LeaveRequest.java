package facultyportal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "emp_leave_request")
public class LeaveRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "EmpLeaveID")
    private Integer id;

    @Column(name = "UserID", nullable = false)
    private int userId;

    @Column(name = "LeaveType", nullable = false)
    private int typeId;

    @Column(name = "ApplyDate", nullable = false)
    private LocalDate applyDate;

    @Column(name = "StartDate", nullable = false)
    private LocalDate startDate;

    @Column(name = "EndDate", nullable = false)
    private LocalDate endDate;

    @Column(name = "ApproveDate")
    private LocalDate decidedOn;

    @Column(name = "NoOfDays", nullable = false)
    private float days;

    @Column(name = "Reason", nullable = false)
    private String reason;

    @Column(name = "AddressDuringLeave", nullable = false)
    private String address;

    @Column(name = "Remark")
    private String remark;

    @Column(name = "HodRemark")
    private String hodRemark;

    @Column(name = "Status", nullable = false)
    private String status;

    protected LeaveRequest() {
    }

    public LeaveRequest(int userId, int typeId, LocalDate applyDate, LocalDate startDate, LocalDate endDate,
            float days, String reason, String address, String remark) {
        this.userId = userId;
        this.typeId = typeId;
        this.applyDate = applyDate;
        this.startDate = startDate;
        this.endDate = endDate;
        this.days = days;
        this.reason = reason;
        this.address = address;
        this.remark = remark;
        this.hodRemark = "";
        this.status = LeaveStatus.PENDING;
    }

    public Integer getId() { return id; }
    public int getUserId() { return userId; }
    public int getTypeId() { return typeId; }
    public String getTypeName() { return LeaveKind.nameOf(typeId); }
    public LocalDate getApplyDate() { return applyDate; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public LocalDate getDecidedOn() { return decidedOn; }
    public float getDays() { return days; }
    public String getReason() { return reason; }
    public String getAddress() { return address; }
    public String getRemark() { return remark; }
    public String getHodRemark() { return hodRemark; }
    public String getStatus() { return status; }

    public boolean isPending() {
        return LeaveStatus.PENDING.equalsIgnoreCase(status);
    }

    public void decide(String newStatus, String remark, LocalDate on) {
        this.status = newStatus;
        this.hodRemark = remark;
        this.decidedOn = on;
    }
}
