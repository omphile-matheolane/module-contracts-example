package com.example.architecture;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a package as part of a module's contract: other modules may depend on
 * the types in it. Applies to the annotated package only, not its sub-packages.
 *
 * <p>Lives outside {@code com.example.bank} so the architecture rules never
 * mistake this package for a module.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PACKAGE)
public @interface ModuleContract {}
