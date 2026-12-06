import java.util.List;

public interface IDay {
    String part_1(String input);
    String part_2(String input);

    default List<String> get_lines(String input) {
        return input.lines().toList();
    }
}