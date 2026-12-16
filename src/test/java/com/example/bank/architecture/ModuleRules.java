package com.example.bank.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.example.architecture.ModuleContract;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.Optional;

/**
 * The three rules from the article (Listings 5, 6 and 7), with the root package
 * as a parameter so RuleSelfTest can run them against fixture classes too.
 * Every package directly under the root is treated as one module.
 */
final class ModuleRules {

    private ModuleRules() {}

    /** Rule 1: modules depend on each other only through contracts. */
    static ArchRule modulesMeetAtContracts(String root) {
        return classes()
                .that().resideInAPackage(root + ".*..")
                .should(reachOtherModulesOnlyThroughContracts(root))
                .as("Modules depend on each other only through contracts");
    }

    /** Rule 2: contracts expose no internal or persistence types. */
    static ArchRule contractsExposeNoInternals(String root) {
        return noClasses()
                .that(DescribedPredicate.<JavaClass>describe("belong to a contract",
                        type -> type.getPackage().isAnnotatedWith(ModuleContract.class)))
                .should().dependOnClassesThat().resideInAnyPackage(
                        root + "..internal..",
                        "jakarta.persistence..",
                        "org.springframework.data..")
                .as("Contracts expose no internal types");
    }

    /** Rule 3: modules form no cycles. */
    static ArchRule modulesHaveNoCycles(String root) {
        return slices()
                .matching(root + ".(*)..")
                .should().beFreeOfCycles()
                .as("Modules form no cycles");
    }

    static ArchCondition<JavaClass> reachOtherModulesOnlyThroughContracts(String root) {
        return new ArchCondition<>("reach other modules only through contracts") {
            @Override
            public void check(JavaClass origin, ConditionEvents events) {
                origin.getDirectDependenciesFromSelf().stream()
                        .filter(d -> crossesModules(root, origin, d.getTargetClass()))
                        .filter(d -> !isContract(d.getTargetClass()))
                        .forEach(d -> events.add(
                                SimpleConditionEvent.violated(d, d.getDescription())));
            }
        };
    }

    static boolean isContract(JavaClass target) {
        return target.getBaseComponentType().getPackage()
                .isAnnotatedWith(ModuleContract.class);
    }

    static boolean crossesModules(String root, JavaClass origin, JavaClass target) {
        Optional<String> to = moduleOf(root, target.getBaseComponentType());
        return to.isPresent() && !to.equals(moduleOf(root, origin));
    }

    // With root "com.example.bank", "com.example.bank.payments.internal" becomes "payments"
    static Optional<String> moduleOf(String root, JavaClass type) {
        String prefix = root + ".";
        String name = type.getPackageName();
        return name.startsWith(prefix)
                ? Optional.of(name.substring(prefix.length()).split("\\.")[0])
                : Optional.empty();
    }
}
