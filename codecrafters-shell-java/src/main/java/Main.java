import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String currentDirectory = System.getProperty("user.dir");

        while (true) {
            System.out.print("$ ");
            String input = scanner.nextLine();

            if (input.equals("exit") || input.equals("exit 0")) {
                break;
            }

            if (input.startsWith("echo ")) {
                System.out.println(input.substring(5));
                continue;
            }

            if (input.equals("pwd")) {
                System.out.println(currentDirectory);
                continue;
            }

            if (input.startsWith("cd ")) {
                String target = input.substring(3).trim();

                if (target.equals("~")) {
                    currentDirectory = System.getenv("HOME");
                    continue;
                }

                File dir;
                if (target.startsWith("/")) {
                    dir = new File(target);
                } else {
                    dir = new File(currentDirectory, target);
                }

                if (dir.exists() && dir.isDirectory()) {
                    currentDirectory = dir.getCanonicalPath();
                } else {
                    System.out.println("cd: " + target + ": No such file or directory");
                }
                continue;
            }

            if (input.startsWith("type ")) {
                String cmd = input.substring(5);

                if (cmd.equals("echo") || cmd.equals("exit") || cmd.equals("type") || cmd.equals("pwd") || cmd.equals("cd")) {
                    System.out.println(cmd + " is a shell builtin");
                } else {
                    String path = System.getenv("PATH");
                    boolean found = false;

                    for (String dir : path.split(":")) {
                        File file = new File(dir, cmd);

                        if (file.exists() && file.canExecute()) {
                            System.out.println(cmd + " is " + file.getAbsolutePath());
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        System.out.println(cmd + ": not found");
                    }
                }
                continue;
            }

            String[] parts = input.split(" ");
            String command = parts[0];

            String path = System.getenv("PATH");
            File executable = null;

            for (String dir : path.split(":")) {
                File file = new File(dir, command);

                if (file.exists() && file.canExecute()) {
                    executable = file;
                    break;
                }
            }

            if (executable != null) {
                List<String> cmd = new ArrayList<>();

                // IMPORTANT: use command name, not absolute path
                cmd.add(command);

                if (parts.length > 1) {
                    cmd.addAll(Arrays.asList(parts).subList(1, parts.length));
                }

                Process process = new ProcessBuilder(cmd)
                        .inheritIO()
                        .start();

                process.waitFor();
            } else {
                System.out.println(command + ": command not found");
            }
        }

        scanner.close();
    }
}