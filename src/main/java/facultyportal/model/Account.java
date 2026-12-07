package facultyportal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A row of the {@code users} table: how a member of staff signs in. */
@Entity
@Table(name = "users")
public class Account {
    @Id
    @Column(name = "UserName")
    private String userName;

    @Column(name = "Password", nullable = false)
    private String passwordHash;

    @Column(name = "UserID", nullable = false)
    private int userId;

    @Column(name = "UserType", nullable = false)
    private String userType;

    @Column(name = "Initials", nullable = false)
    private String initials;

    protected Account() {
    }

    public Account(String userName, String passwordHash, int userId, Role role, String initials) {
        this.userName = userName;
        this.passwordHash = passwordHash;
        this.userId = userId;
        this.userType = role.dbValue();
        this.initials = initials;
    }

    public String getUserName() { return userName; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public int getUserId() { return userId; }
    public Role getRole() { return Role.fromDb(userType); }
    public String getInitials() { return initials; }
}
