package impact.model;

import java.nio.file.Path;
import java.util.List;

/**
 * Facts about one top-level type.
 *
 * @param name    fully qualified name
 * @param form    class, interface, enum or record
 * @param file    source file that declares it
 * @param lines   number of lines in that file
 * @param members fields, methods and constructors that can be changed
 */
public record TypeInfo(String name, String form, Path file, int lines, List<MemberId> members) {

    public TypeInfo {
        members = List.copyOf(members);
    }

    public String simpleName() {
        return name.substring(name.lastIndexOf('.') + 1);
    }
}
