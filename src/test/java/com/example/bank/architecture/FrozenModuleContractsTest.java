package com.example.bank.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchIgnore;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.freeze.FreezingArchRule;

/**
 * Listing 8. This codebase has no violations, so the plain rule in
 * ModuleContractsTest is enough. On a codebase that already has violations,
 * use this version instead:
 *
 * <ol>
 *   <li>Remove {@code @ArchIgnore} and set {@code freeze.store.default.allowStoreCreation=true}
 *       in {@code archunit.properties}.</li>
 *   <li>Run the tests once. ArchUnit saves today's violations under
 *       {@code src/test/resources/archunit_store}.</li>
 *   <li>Commit that folder and set {@code allowStoreCreation} back to false.</li>
 * </ol>
 *
 * Keep the description passed to {@code as()} stable. ArchUnit finds the saved
 * violations by it, so rewording it makes the rule look new and accepts every
 * current violation as the new baseline.
 */
@ArchIgnore(reason = "Enable when adopting the rules on a codebase with existing violations")
@AnalyzeClasses(packages = "com.example.bank",
        importOptions = ImportOption.DoNotIncludeTests.class)
class FrozenModuleContractsTest {

    @ArchTest
    static final ArchRule modules_meet_at_contracts =
            FreezingArchRule.freeze(ModuleRules.modulesMeetAtContracts(ModuleContractsTest.ROOT));
}
