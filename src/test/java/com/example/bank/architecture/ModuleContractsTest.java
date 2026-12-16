package com.example.bank.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Fails the build when a module goes around a contract. Needs no database. */
@AnalyzeClasses(packages = "com.example.bank",
        importOptions = ImportOption.DoNotIncludeTests.class)
class ModuleContractsTest {

    static final String ROOT = "com.example.bank";

    @ArchTest
    static final ArchRule modules_meet_at_contracts = ModuleRules.modulesMeetAtContracts(ROOT);

    @ArchTest
    static final ArchRule contracts_expose_no_internals = ModuleRules.contractsExposeNoInternals(ROOT);

    @ArchTest
    static final ArchRule modules_have_no_cycles = ModuleRules.modulesHaveNoCycles(ROOT);
}
