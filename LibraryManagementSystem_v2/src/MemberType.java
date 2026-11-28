/** The member types allowed in ADD_MEMBER. Each one knows how to create its member. */
public enum MemberType {
    STUDENT, STAFF, FACULTY;

    public Member create(String id, String name) {
        return switch (this) {
            case STUDENT -> new Student(id, name);
            case STAFF -> new Staff(id, name);
            case FACULTY -> new Faculty(id, name);
        };
    }
}
