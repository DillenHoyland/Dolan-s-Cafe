import java.util.ArrayList;

public class CommandManager {

    private ArrayList<Command> listOfCommands = new ArrayList<>();

    public void executeCommand(Command command) {
        command.execute();
        listOfCommands.add(command);
    }

    public void undo() {
        if (!listOfCommands.isEmpty()) {
            Command last = listOfCommands.remove(listOfCommands.size() - 1);
            last.undo();
        }
    }

    public boolean hasHistory() {
        return !listOfCommands.isEmpty();
    }

    public void clear() {
        listOfCommands.clear();
    }
}