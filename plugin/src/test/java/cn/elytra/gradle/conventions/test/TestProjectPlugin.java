package cn.elytra.gradle.conventions.test;

import java.nio.file.Path;
import java.util.stream.Stream;

import org.gradle.testkit.runner.GradleRunner;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

public class TestProjectPlugin {

    static Stream<Arguments> lastFiveVersions() {
        return TestSettingsPlugin.lastFiveVersions();
    }

    @ParameterizedTest(name = "Test Project Plugin #{index} | GTNH {0}")
    @MethodSource("lastFiveVersions")
    void test(String version, @TempDir Path projectDir) {
        HelperKt.writeTextFromClasspath(
            projectDir.resolve("build.gradle.kts"),
            "testcase/project/build_gradle_kts.txt",
            s -> s.replace("@VERSION@", version));

        GradleRunner.create()
            .withProjectDir(projectDir.toFile())
            .withPluginClasspath()
            .withArguments("build", "--stacktrace")
            .forwardOutput()
            .build();
    }

}
