package facultyportal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "subjects_master")
public class Subject {
    @Id
    @Column(name = "SubID")
    private int id;

    @Column(name = "SubName", nullable = false)
    private String name;

    @Column(name = "SubCode")
    private String code;

    @Column(name = "SubShortName", nullable = false)
    private String shortName;

    public int getId() { return id; }
    public String getName() { return name.trim(); }
    public String getCode() { return code; }
    public String getShortName() { return shortName.trim(); }
}
