package facultyportal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "departments")
public class Department {
    @Id
    @Column(name = "DepID")
    private int id;

    @Column(name = "DepName", nullable = false)
    private String name;

    @Column(name = "ShortName")
    private String shortName;

    public int getId() { return id; }
    public String getName() { return name; }
    public String getShortName() { return shortName; }
}
