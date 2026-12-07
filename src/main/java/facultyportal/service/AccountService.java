package facultyportal.service;

import facultyportal.db.Database;
import facultyportal.model.Account;
import facultyportal.model.Department;
import facultyportal.model.Employee;
import facultyportal.model.LeaveBalance;
import facultyportal.model.Role;
import facultyportal.security.CurrentUser;
import facultyportal.security.PasswordHasher;
import facultyportal.security.Passwords;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class AccountService {
    private final Database db;

    public AccountService(Database db) {
        this.db = db;
    }

    /** The signed-in user, or empty when the name or password is wrong. */
    public Optional<CurrentUser> signIn(String userName, String password) {
        if (userName == null || userName.isBlank() || password == null || password.length() > Passwords.MAX_LENGTH) {
            PasswordHasher.verifyDummy(password == null ? "" : "x");
            return Optional.empty();
        }
        return db.inTransaction(s -> {
            Account account = s.find(Account.class, userName.strip());
            if (account == null) {
                PasswordHasher.verifyDummy(password);
                return Optional.empty();
            }
            if (!PasswordHasher.verify(password, account.getPasswordHash())) {
                return Optional.empty();
            }
            if (PasswordHasher.needsRehash(account.getPasswordHash())) {
                account.setPasswordHash(PasswordHasher.hash(password));
            }
            Employee employee = s.find(Employee.class, account.getUserId());
            if (employee == null) {
                return Optional.empty();
            }
            return Optional.of(new CurrentUser(account.getUserId(), account.getUserName(), account.getRole(),
                    employee.getDepartmentId(), employee.getGender(), employee.getDisplayName(),
                    account.getInitials()));
        });
    }

    public void changePassword(CurrentUser user, String current, String next, String repeat) {
        String problem = Passwords.problem(next, user.userName());
        if (problem != null) {
            throw new UserError(problem);
        }
        if (!next.equals(repeat)) {
            throw new UserError("The two new passwords don't match.");
        }
        db.run(s -> {
            Account account = s.find(Account.class, user.userName());
            if (account == null || !PasswordHasher.verify(current == null ? "" : current, account.getPasswordHash())) {
                throw new UserError("Your current password is not right.");
            }
            account.setPasswordHash(PasswordHasher.hash(next));
        });
    }

    /** Accounts in the head's department, for the reset page. */
    public List<StaffMember> staff(int departmentId) {
        return db.inTransaction(s -> s.createSelectionQuery(
                "select new facultyportal.service.StaffMember(a.userName, a.initials, e.firstName, e.lastName, e.salutation, a.userType) "
                        + "from Account a join Employee e on e.id = a.userId where e.departmentId = :dep "
                        + "order by e.firstName, e.lastName", StaffMember.class)
                .setParameter("dep", departmentId).getResultList());
    }

    /** Gives the account a new one-time password and returns it. */
    public String resetPassword(CurrentUser hod, String userName) {
        String temporary = Passwords.temporary();
        db.run(s -> {
            Account account = userName == null ? null : s.find(Account.class, userName.strip());
            Employee employee = account == null ? null : s.find(Employee.class, account.getUserId());
            if (employee == null || employee.getDepartmentId() != hod.departmentId()) {
                throw new UserError("No one in your department has that user name.");
            }
            account.setPasswordHash(PasswordHasher.hash(temporary));
        });
        return temporary;
    }

    public record NewStaff(String salutation, String first, String middle, String last, String gender,
            String designation, String category, String type, String role, String birthDate, String joinDate) {
    }

    public record Created(String userName, String temporaryPassword) {
    }

    public Created addStaff(CurrentUser hod, NewStaff form) {
        String salutation = Text.required(form.salutation(), "the title", 10);
        String first = Text.required(form.first(), "the first name", 50);
        String middle = Text.optional(form.middle(), "the middle name", 50);
        String last = Text.required(form.last(), "the last name", 50);
        String gender = switch (String.valueOf(form.gender())) {
            case "M", "F" -> form.gender();
            default -> throw new UserError("Pick a gender.");
        };
        String designation = switch (String.valueOf(form.designation())) {
            case "Professor", "Associate Professor", "Assistant Professor", "Non-Technical Staff" -> form.designation();
            default -> throw new UserError("Pick a designation.");
        };
        String category = switch (String.valueOf(form.category())) {
            case "GIA", "SFI" -> form.category();
            default -> throw new UserError("Pick a category.");
        };
        String type = switch (String.valueOf(form.type())) {
            case "Permanent", "Visiting" -> form.type();
            default -> throw new UserError("Pick permanent or visiting.");
        };
        Role role = switch (String.valueOf(form.role())) {
            case "teaching" -> Role.FACULTY;
            case "nontech" -> Role.NON_TEACHING;
            default -> throw new UserError("Pick teaching or non-teaching staff.");
        };
        LocalDate birth = Text.date(form.birthDate(), "a birth date");
        LocalDate join = Text.date(form.joinDate(), "a joining date");
        if (!birth.isBefore(LocalDate.now().minusYears(17))) {
            throw new UserError("Check the birth date.");
        }
        if (join.isBefore(birth)) {
            throw new UserError("The joining date can't be before the birth date.");
        }
        String initials = initial(first) + (middle.isEmpty() ? "" : initial(middle)) + initial(last);
        String temporary = Passwords.temporary();
        String userName = db.inTransaction(s -> {
            Department department = s.find(Department.class, hod.departmentId());
            String prefix = department == null || department.getShortName() == null ? "" : department.getShortName();
            String base = (prefix + initials).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
            String candidate = base;
            for (int n = 2; s.find(Account.class, candidate) != null; n++) {
                candidate = base + n;
            }
            Employee e = new Employee();
            e.setSalutation(salutation);
            e.setFirstName(first);
            e.setMiddleName(middle.isEmpty() ? null : middle);
            e.setLastName(last);
            e.setGender(gender);
            e.setDesignation(designation);
            e.setCategory(category);
            e.setType(type);
            e.setBirthDate(birth);
            e.setJoinDate(join);
            e.setDepartmentId(hod.departmentId());
            s.persist(e);
            s.flush();
            s.persist(new Account(candidate, PasswordHasher.hash(temporary), e.getId(), role, initials));
            s.persist(new LeaveBalance(e.getId()));
            return candidate;
        });
        return new Created(userName, temporary);
    }

    private static String initial(String name) {
        int cp = name.codePointAt(0);
        return new String(Character.toChars(Character.toUpperCase(cp)));
    }
}
