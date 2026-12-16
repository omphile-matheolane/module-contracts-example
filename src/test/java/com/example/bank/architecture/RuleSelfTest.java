package com.example.bank.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.EvaluationResult;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * The rules can be wrong too. A mistyped root would make every rule pass
 * forever, so each rule is checked against fixture classes (under
 * com.example.fixture) that contain one deliberate violation.
 */
class RuleSelfTest {

    static final String FIXTURE_ROOT = "com.example.fixture";

    static JavaClasses fixtures;

    @BeforeAll
    static void importFixtures() {
        fixtures = new ClassFileImporter().importPackages(FIXTURE_ROOT);
    }

    @Test
    void rule1_reportsAModuleThatReachesIntoAnotherModulesInternals() {
        EvaluationResult result = ModuleRules.modulesMeetAtContracts(FIXTURE_ROOT).evaluate(fixtures);

        List<String> details = result.getFailureReport().getDetails();
        assertThat(result.hasViolation()).isTrue();
        assertThat(details).allMatch(line -> line.contains("BetaClient") && line.contains("AlphaSecret"));
        assertThat(details).noneMatch(line -> line.contains("AlphaApi") || line.contains("Gamma"));
    }

    @Test
    void rule2_reportsAContractThatExposesAnInternalType() {
        EvaluationResult result = ModuleRules.contractsExposeNoInternals(FIXTURE_ROOT).evaluate(fixtures);

        assertThat(result.hasViolation()).isTrue();
        assertThat(result.getFailureReport().getDetails())
                .allMatch(line -> line.contains("LeakyContract"));
    }

    @Test
    void rule3_reportsTwoModulesThatDependOnEachOther() {
        EvaluationResult result = ModuleRules.modulesHaveNoCycles(FIXTURE_ROOT).evaluate(fixtures);

        assertThat(result.hasViolation()).isTrue();
        assertThat(String.join("\n", result.getFailureReport().getDetails()))
                .contains("alpha").contains("gamma");
    }
}
