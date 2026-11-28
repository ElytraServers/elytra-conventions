package cn.elytra.gradle.conventions.test;

import java.nio.file.Path;
import java.util.stream.Stream;

import org.gradle.testkit.runner.GradleRunner;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

public class TestSettingsPlugin {

    static Stream<Arguments> lastFiveVersions() {
        try {
            return HelperKt.getTestManifestVersions().stream().map(Arguments::of);
        } catch (IllegalStateException e) {
            System.err.println("Unable to get the manifests!");
            e.printStackTrace(System.err);
            // alternative tests if the GitHub is down
            return Stream.of("2.9.0").map(Arguments::of);
        }
    }

    @ParameterizedTest(name = "Test Settings Plugin #{index} | GTNH {0}")
    @MethodSource("lastFiveVersions")
    void test(final String version, final @TempDir Path projectDir) {
        HelperKt
            .writeTextFromClasspath(projectDir.resolve("build.gradle.kts"), "testcase/settings/build_gradle_kts.txt");
        HelperKt.writeTextFromClasspath(
            projectDir.resolve("settings.gradle.kts"),
            "testcase/settings/settings_gradle_kts.txt",
            s -> s.replace("@VERSION@", version));

        GradleRunner.create()
            .withProjectDir(projectDir.toFile())
            .withPluginClasspath()
            .withArguments("build", "--stacktrace")
            .forwardOutput()
            .build();
    }

}
