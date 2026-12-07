package facultyportal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** A member of staff. The login for this person is an {@link Account} with the same id. */
@Entity
@Table(name = "employees")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @Column(name = "Salutation")
    private String salutation;

    @Column(name = "FirstName", nullable = false)
    private String firstName;

    @Column(name = "MiddleName")
    private String middleName;

    @Column(name = "LastName")
    private String lastName;

    @Column(name = "BirthDate")
    private LocalDate birthDate;

    @Column(name = "JoinDate")
    private LocalDate joinDate;

    @Column(name = "Gender")
    private String gender;

    @Column(name = "DepID", nullable = false)
    private int departmentId;

    @Column(name = "Designation", nullable = false)
    private String designation;

    @Column(name = "Category", nullable = false)
    private String category;

    @Column(name = "Type", nullable = false)
    private String type;

    public Integer getId() { return id; }
    public String getSalutation() { return salutation; }
    public void setSalutation(String salutation) { this.salutation = salutation; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public LocalDate getJoinDate() { return joinDate; }
    public void setJoinDate(LocalDate joinDate) { this.joinDate = joinDate; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public int getDepartmentId() { return departmentId; }
    public void setDepartmentId(int departmentId) { this.departmentId = departmentId; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    /** "Prof. Meera Iyer", without the middle name. */
    public String getDisplayName() {
        StringBuilder name = new StringBuilder();
        if (salutation != null && !salutation.isBlank()) {
            name.append(salutation.trim()).append(' ');
        }
        name.append(firstName.trim());
        if (lastName != null && !lastName.isBlank()) {
            name.append(' ').append(lastName.trim());
        }
        return name.toString();
    }
}
