package kz.kaznaru.capstone.service.access;

/** Қазір жүйеде кім отыр. Әдепкіде — тіркеуші. */
public class CurrentUser {
    private Role role = Role.RECEPTIONIST;
    private long id;

    public void login(Role role, long id) {
        this.role = role;
        this.id = id;
    }

    public Role role() {
        return role;
    }

    public long id() {
        return id;
    }

    public String describe() {
        return role == Role.RECEPTIONIST ? role.label() : role.label() + " #" + id;
    }
}