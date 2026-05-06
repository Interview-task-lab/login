package org.halkKatilim.utility.terminal;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.halkKatilim.utility.terminal.TerminalText.*;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

@Slf4j
@Component
public class Terminal {

    public Terminal() {
    }

    public void runShellScript(String scriptPath) {
        ProcessBuilder pb = new ProcessBuilder("bash", scriptPath);
        execute(pb, scriptPath);
    }

    public void runShellScriptWithParameter(String scriptPath, String... parameters) {
        List<String> command = new ArrayList<>();
        command.add("bash");
        command.add(scriptPath);
        Collections.addAll(command, parameters);

        ProcessBuilder pb = new ProcessBuilder(command);
        execute(pb, scriptPath);
    }

    private void execute(ProcessBuilder pb, String description) {
        try {
            pb.inheritIO();
            log.info(RUNNING_SHELL_SCRIPT, description);

            Process process = pb.start();
            int exitCode = process.waitFor();

            log.info(SHELL_SCRIPT_EXIT_CODE, exitCode);

            if (exitCode != 0) {
                log.error(SHELL_SCRIPT_FAILED, exitCode);
                throw new RuntimeException(String.format(SHELL_SCRIPT_FAILED_EXCEPTION, exitCode));
            } else {
                log.info(SHELL_SCRIPT_SUCCESS);
            }
        } catch (IOException | InterruptedException e) {
            log.error(SHELL_SCRIPT_FAILED_TO_RUN, e.getMessage());
            throw new RuntimeException(String.format(SHELL_SCRIPT_RUN_EXCEPTION, e.getMessage()), e);
        }
    }
}
